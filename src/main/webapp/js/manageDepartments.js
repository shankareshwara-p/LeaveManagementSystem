$(document).ready(function () {
  let departments = [];
  let departmentFieldsCache = null; // <-- Local cache inside document scope

  const table = $("#departments-list").DataTable({
    data: [],
    columns: [
      { title: "Department Name", data: "name" },
      { title: "Department Code", data: "code" },
      { title: "Action", data: "action" },
    ],
  });

  // ================== FETCH DEPARTMENTS ==================
  async function fetchDepartments() {
    try {
      const response = await $.ajax({
        url: "http://localhost:8080/LeaveManagementSystem/AdminServlet",
        method: "GET",
        data: { action: "getDepartments" },
        dataType: "json",
      });

      if (response?.success && response.data) {
        departments = response.data;
        renderTableData();
      } else {
        alert(response.message || "Failed to fetch departments.");
      }
    } catch (error) {
      console.error("Error fetching departments:", error);
      alert("Something went wrong while fetching departments.");
    }
  }

  function renderTableData() {
    table.clear();
    departments.forEach((dept) => {
      table.row.add({
        name: dept.name || "N/A",
        code: dept.code || "N/A",
        action: `
          <div class="flex justify-center gap-3">
            <button class="edit-department text-blue-500 hover:text-blue-700" data-id="${dept.id}" title="Edit">
              <i class="fa-solid fa-pen-to-square text-xl"></i>
            </button>
            <button class="delete-department text-red-500 hover:text-red-700" data-id="${dept.id}" title="Delete">
              <i class="fa-solid fa-trash text-xl"></i>
            </button>
          </div>
        `,
      });
    });
    table.draw();
  }

//   // ================== RENDER FIELDS ==================
//   async function renderDepartmentFields(containerId, department = null) {
//     try {
//       $(containerId).empty();

//       // Load JSON once and cache it
//       if (!departmentFieldsCache) {
//         const data = await $.getJSON("../data/dynamic_field_data.json");
//         departmentFieldsCache = data.departmentFields;
//       }

//       // Render from cache
//       departmentFieldsCache.forEach((field) => {
//         const htmlField = createField(field);
//         if (department && department[field.id] !== undefined) {
//           $(htmlField).find("input, textarea, select").val(department[field.id]);
//         }
//         $(containerId).append(htmlField);
//       });
//     } catch (error) {
//       console.error("Error rendering department fields:", error);
//     }
//   }
  ///
  async function renderDepartmentFields(containerId, department = null) {
  try {
    $(containerId).empty();

    // Load JSON once and cache it
    if (!departmentFieldsCache) {
      const data = await $.getJSON("../data/dynamic_field_data.json");
      departmentFieldsCache = data.departmentFields;
    }

    departmentFieldsCache.forEach((field) => {
      // Create jQuery object from string
      const $htmlField = $(createField(field));

      // Prefill value in edit mode
      if (department && department[field.id] !== undefined) {
        $htmlField.find("input, textarea, select").val(department[field.id]);
      }

      // Append to container
      $(containerId).append($htmlField);
    });
  } catch (error) {
    console.error("Error rendering department fields:", error);
  }
}


  // ================== ADD / EDIT / DELETE HANDLERS ==================
  $(document).on("click", "#add-department", async function () {
    await renderDepartmentFields("#department-add-fields");
    $("#add-department-modal").removeClass("hidden");
  });

  $(document).on("click", "#cancel-add-department, #close-add-department-modal", function () {
    $("#add-department-modal").addClass("hidden");
  });

  $(document).on("submit", "#department-add-form", async function (e) {
    e.preventDefault();
    const formData = $(this).serialize();
    const user = JSON.parse(sessionStorage.getItem("user"));

    try {
      const response = await $.ajax({
        url: "http://localhost:8080/LeaveManagementSystem/AdminServlet",
        method: "POST",
        data: formData + `&action=addDepartment&adminId=${user.id}`,
        dataType: "json",
      });

      if (response.success) {
        showToast({ heading: "Success", text: response.message, icon: "success" });
        $("#add-department-modal").addClass("hidden");
        await fetchDepartments();
      } else {
        showToast({ heading: "Error", text: response.message, icon: "error" });
      }
    } catch (error) {
      console.error("Error adding department:", error);
      showToast({ heading: "Error", text: "Something went wrong.", icon: "error" });
    }
  });

 // ========================== OPEN EDIT DEPARTMENT MODAL ==========================
$(document).on("click", ".edit-department", async function () {
    const deptId = $(this).data("id");
    const dept = departments.find(d => d.id === deptId);
    if (!dept) return;

    // Store department ID in form
    $("#edit-department-form").data("departmentId", dept.id);

    await renderDepartmentFields("#department-edit-fields", dept);
    $("#edit-department-modal").removeClass("hidden");
});

$(document).on("click", "#cancel-edit-department", function () {
    $("#edit-department-modal").addClass("hidden");
    $("#edit-department-form").removeData("departmentId"); // reset
});

// ========================== SUBMIT EDIT DEPARTMENT ==========================
$(document).on("submit", "#edit-department-form", async function (e) {
    e.preventDefault();
    const $form = $(this);
    let allValid = true;
    let warning = '';

    // Validate each field
    for (const field of $form.serializeArray()) {
        const $input = $form.find(`[name="${field.name}"]`);
        const result = validateField({ $input });
        if (!result.valid) {
            allValid = false;
            warning = result.warning;
            break;
        }
    }

    if (!allValid) {
        showToast({ heading: "Warning", text: warning, icon: "warning" });
        return;
    }

    const id = $form.data("departmentId"); // get ID from form
    if (!id) return;

    const user = JSON.parse(sessionStorage.getItem("user"));

    // Collect form inputs using serializeArray()
    const formArray = $form.serializeArray();
    // Add extra fields
    formArray.push(
        { name: "action", value: "updateDepartment" },
        { name: "id", value: id },
        { name: "adminId", value: user.id }
    );

    // Convert to JSON object
    const jsonData = {};
    formArray.forEach(item => {
        jsonData[item.name] = item.value;
    });

    console.log("jsonData", jsonData);

    try {
        const response = await $.ajax({
            url: "http://localhost:8080/LeaveManagementSystem/AdminServlet",
            method: "PUT",
            data: JSON.stringify(jsonData),
            contentType: "application/json",
            dataType: "json"
        });

        if (response.success) {
            showToast({ heading: "Success", text: response.message, icon: "success" });
            $("#edit-department-modal").addClass("hidden");
            $("#edit-department-form").removeData("departmentId"); // reset
            await fetchDepartments(); // refresh department table
        } else {
            showToast({ heading: "Error", text: response.message, icon: "error" });
        }
    } catch (err) {
        console.error("Error editing department:", err);
        showToast({ heading: "Error", text: "Something went wrong.", icon: "error" });
    }
});


// ================== DELETE ==================
let deleteDeptId = null;

// Open delete modal
$(document).on("click", ".delete-department", function () {
  deleteDeptId = $(this).data("id");
  $("#delete-department-modal").removeClass("hidden");
});

// Cancel delete
$(document).on("click", "#cancel-delete-department", function () {
  $("#delete-department-modal").addClass("hidden");
  deleteDeptId = null;
});

// Confirm delete
$(document).on("click", "#confirm-delete-department", async function () {
  if (!deleteDeptId) return;
    const user = JSON.parse(sessionStorage.getItem("user"));

  try {
    const response = await $.ajax({
      url: `http://localhost:8080/LeaveManagementSystem/AdminServlet?id=${deleteDeptId}&action=deleteDepartment&adminId=${user.id}`,
      method: "DELETE",  // use DELETE method
      dataType: "json",
    });

    if (response.success) {
      showToast({ heading: "Success", text: response.message, icon: "success" });
      // Remove deleted department from local array
      departments = departments.filter(d => d.id !== deleteDeptId);
      renderTableData();
    } else {
      showToast({ heading: "Error", text: response.message, icon: "error" });
    }
  } catch (error) {
    console.error("Error deleting department:", error);
    showToast({ heading: "Error", text: "Something went wrong.", icon: "error" });
  } finally {
    $("#delete-department-modal").addClass("hidden");
    deleteDeptId = null;
  }
});


  // ================== INIT ==================
  fetchDepartments();
});
