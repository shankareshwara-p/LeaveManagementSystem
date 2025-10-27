$(document).ready(function () {
  let leaveTypes = [];
  let leaveTypeFieldsCache = null; // <-- Local cache

  const table = $("#leave-types-list").DataTable({
    data: [],
    columns: [
      { title: "Leave Type Name", data: "leaveName" },
      { title: "Description", data: "description" }, // optional
      { title: "Action", data: "action" },
    ],
  });

  // ========================== FETCH / RENDER ==========================
  async function fetchLeaveTypes() {
    try {
      const response = await $.ajax({
        url: "http://localhost:8080/LeaveManagementSystem/LeaveTypeServlet",
        method: "GET",
        dataType: "json",
      });

      if (response && response.data) {
        leaveTypes = response.data;
      }
      renderTable();
    } catch (err) {
      console.error("Error fetching leave types:", err);
      alert("Failed to load leave types from server.");
    }
  }

  function renderTable() {
    table.clear();
    leaveTypes.forEach((type) => {
      table.row.add({
        leaveName: type.name || "N/A",
        description: type.description || "",
        action: `
          <div class="flex justify-center gap-3">
            <button class="edit-leave-type text-blue-500 hover:text-blue-700" data-id="${type.id}" title="Edit">
              <i class="fa-solid fa-pen-to-square text-xl"></i>
            </button>
            <button class="delete-leave-type text-red-500 hover:text-red-700" data-id="${type.id}" title="Delete">
              <i class="fa-solid fa-trash text-xl"></i>
            </button>
          </div>
        `,
      });
    });
    table.draw();
  }

  // ========================== RENDER FIELDS ==========================
  async function renderLeaveTypeFields(formId, leaveType = null) {
    $(formId).empty();

    try {
      // Load JSON once
      if (!leaveTypeFieldsCache) {
        const data = await $.getJSON("../data/dynamic_field_data.json");
        leaveTypeFieldsCache = data.leaveTypeFields;
      }

      leaveTypeFieldsCache.forEach((field) => {
        const htmlField = createField(field);

        // Prefill values in edit mode
        if (leaveType && leaveType[field.id] !== undefined) {
          $(htmlField).find("input, textarea, select").val(leaveType[field.id]);
        }

        $(formId).append(htmlField);
      });
    } catch (err) {
      console.error("Error rendering leave type fields:", err);
    }
  }

  // ========================== ADD LEAVE TYPE ==========================
  $(document).on("click", "#add-leave-type", async function () {
    await renderLeaveTypeFields("#leave-type-add-fields");
    $("#add-leave-type-modal").removeClass("hidden");
  });

  $(document).on("click", "#close-add-leave-type-modal, #cancel-add-leave-type", function () {
    $("#add-leave-type-modal").addClass("hidden");
  });

  $('#leave-type-add-form').on('input change', 'input', function () {
    validateField({ $input: $(this) });
  });

  $(document).on("submit", "#leave-type-add-form", async function (e) {
    e.preventDefault();
    const $form = $(this);
    let allValid = true;
    let warning = '';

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
    const user = JSON.parse(sessionStorage.getItem("user"));
    try {
      const formData = $form.serialize();
      const response = await $.ajax({
        url: "http://localhost:8080/LeaveManagementSystem/AdminServlet",
        method: "POST",
        data: formData + `&action=addLeaveType&adminId=${user.id}`,
        dataType: "json",
      });

      if (response.success) {
        showToast({ heading: "Success", text: response.message, icon: "success" });
        $("#add-leave-type-modal").addClass("hidden");
        await fetchLeaveTypes();
      } else {
        showToast({ heading: "Error", text: response.message, icon: "error" });
      }
    } catch (err) {
      console.error("Error adding leave type:", err);
      showToast({ heading: "Error", text: "Something went wrong.", icon: "error" });
    }
  });

  // ========================== EDIT LEAVE TYPE ==========================
  $(document).on("click", ".edit-leave-type", async function () {
    const id = $(this).data("id");
    const leaveType = leaveTypes.find(l => l.id === id);
    if (!leaveType) return;


  $("#edit-leave-type-form").data("leaveTypeId", id);
    await renderLeaveTypeFields("#leave-type-edit-fields", leaveType);
    $("#edit-leave-type-modal").removeClass("hidden");
  });

  $(document).on("click", "#cancel-edit-leave-type", function () {
    $("#edit-leave-type-modal").addClass("hidden");
  });

$(document).on("submit", "#edit-leave-type-form", async function (e) {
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

  const id = $form.data("leaveTypeId"); // get ID from form
  if (!id) return;

  const user = JSON.parse(sessionStorage.getItem("user"));

  // Use serializeArray() to collect all form inputs
  const formArray = $form.serializeArray(); 
  // Add extra fields like action, id, adminId
  formArray.push(
    { name: "action", value: "updateLeaveType" },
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
      $("#edit-leave-type-modal").addClass("hidden");
      await fetchLeaveTypes();
    } else {
      showToast({ heading: "Error", text: response.message, icon: "error" });
    }
  } catch (err) {
    console.error("Error editing leave type:", err);
    showToast({ heading: "Error", text: "Something went wrong.", icon: "error" });
  }
});




 // ========================== DELETE LEAVE TYPE ==========================
let deleteLeaveTypeId = null;

// Open delete modal
$(document).on("click", ".delete-leave-type", function () {
  deleteLeaveTypeId = $(this).data("id");
  $("#delete-leave-type-modal").removeClass("hidden");
});

// Cancel delete
$(document).on("click", "#cancel-delete-leave-type", function () {
  $("#delete-leave-type-modal").addClass("hidden");
  deleteLeaveTypeId = null;
});

// Confirm delete
$(document).on("click", "#confirm-delete-leave-type", async function () {
  if (!deleteLeaveTypeId) return;
    const user = JSON.parse(sessionStorage.getItem("user"));
  try {
    const response = await $.ajax({
      url: `http://localhost:8080/LeaveManagementSystem/AdminServlet?id=${deleteLeaveTypeId}&action=deleteLeaveType&adminId=${user.id}`,
      method: "DELETE",  // use DELETE method
      dataType: "json",
    });

    if (response.success) {
      showToast({ heading: "Success", text: response.message, icon: "success" });
      leaveTypes = leaveTypes.filter(l => l.id !== deleteLeaveTypeId);
      renderTable();
    } else {
      showToast({ heading: "Error", text: response.message, icon: "error" });
    }
  } catch (err) {
    console.error("Error deleting leave type:", err);
    showToast({ heading: "Error", text: "Something went wrong.", icon: "error" });
  } finally {
    $("#delete-leave-type-modal").addClass("hidden");
    deleteLeaveTypeId = null;
  }
});
  // ========================== INIT ==========================
  fetchLeaveTypes();
});
