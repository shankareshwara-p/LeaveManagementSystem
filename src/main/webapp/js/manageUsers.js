$(document).ready(function () {
  let employees = [];
  let departments = [];
  let managers = [];
  let roleFieldsCache = null;
  const table = $("#my-employees-list").DataTable({
    data: [],
    columns: [
      { title: "Email", data: "email" },
      { title: "Name", data: "name" },
      { title: "Phone", data: "phone" },
      { title: "City", data: "city" },
      { title: "Department", data: "department_name" },
      { title: "Department Code", data: "department_code" },
      { title: "Role", data: "role" },
      { title: "View Details", data: "view_details" },
      { title: "Action", data: "action" },
    ],
  });

  async function renderTableFields() {
    try {
      const response = await $.ajax({
        url: "http://localhost:8080/LeaveManagementSystem/AdminServlet",
        type: "GET",
        data: { action: "getMyEmployees" },
        dataType: "json",
      });

      employees = response;
      if (employees?.success && Array.isArray(employees.data)) {
        table.clear();
        employees.data.forEach((emp) => {
          table.row.add({
            email: emp.email || "N/A",
            name: emp.name || "N/A",
            phone: emp.phone || "N/A",
            city: emp.city || "N/A",
            department_name: emp.department_name || "N/A",
            department_code: emp.department_code || "N/A",
            role:
              emp.role === "MANAGER"
                ? `<p class='text-green-500'>${emp.role}</p>`
                : emp.role === "EMPLOYEE"
                ? `<p class='text-red-500'>${emp.role}</p>`
                : `<p class='text-blue-500'>N/A</p>`,

            view_details: `
                            <button type="button" title="View Details"
                                data-id="${emp.id}"
                                class="employee-view-details w-full text-black border border-gray-300 rounded-md bg-yellow-500 py-2 hover:bg-yellow-700">
                                View Details
                            </button>`,
            action: `
                            <div>
                                <button  class="edit-user text-blue-500 hover:text-blue-700" data-id="${emp.id}">
                                    <i class="fa-solid fa-pen-to-square text-xl"></i>
                                </button>
                                <button  class="delete-user  text-red-500 hover:text-red-700" data-id="${emp.id}">
                                    <i class="fa-solid fa-trash text-xl"></i>
                                </button>
                            </div>
                        `,
          });
        });
        table.draw();
      }
    } catch (error) {
      console.error(error);
      $.toast({
        heading: "Error",
        text: "Failed to load employee data.",
        position: "top-right",
        stack: false,
        icon: "error",
      });
    }
  }

      $(document).on("click", ".employee-view-details", async function (e) {
       e.stopPropagation();

  const $panel = $("#details-pannel");

  // Open the sidebar
  if ($panel.hasClass("translate-x-full")) {
    $panel.removeClass("translate-x-full");
  }

  console.log("hhhh");

  const id = $(this).data("id");
       const details = await getEmployeeById(id);

if (details) {
    $("#details-pannel").html(`
        <div class="p-6 bg-white dark:bg-gray-800 rounded-lg shadow-md text-gray-900 dark:text-gray-100 space-y-4">
            <h2 class="text-xl font-semibold mb-4 border-b pb-2 border-gray-300 dark:border-gray-700">Employee Details</h2>

            <div class="grid grid-cols-1 md:grid-cols-2 gap-4">
                <p><span class="font-medium">Employee Name:</span> <span class="text-orange-500">${details.name}</span></p>
                <p><span class="font-medium">Email:</span> <span class="text-orange-500">${details.email}</span></p>

                <p><span class="font-medium">Phone:</span> <span class="text-orange-500">${details.phone}</span></p>
                <p><span class="font-medium">Date of Birth:</span> <span class="text-orange-500">${details.dob}</span></p>

                <p><span class="font-medium">Gender:</span> <span class="text-orange-500">${details.gender || 'N/A'}</span></p>
                <p><span class="font-medium">Address:</span> <span class="text-orange-500">${details.address}, ${details.city}, ${details.country}</span></p>

                <p><span class="font-medium">Department:</span> <span class="text-orange-500">${details.department_name} (${details.department_code})</span></p>
                <p><span class="font-medium">Manager ID:</span> <span class="text-orange-500">${details.manager_id || 'N/A'}</span></p>

                <p><span class="font-medium">Role:</span> <span class="text-orange-500">${details.role}</span></p>
                <p><span class="font-medium">Balance Leave:</span> <span class="text-orange-500">${details.balance_leave || 0}</span></p>
            </div>
        </div>
    `);
}

    });

    $(document).on("click", function (e) {
  if (!$(e.target).closest("#details-pannel, .employee-view-details").length) {
    $("#details-pannel").addClass("translate-x-full");
  }
});

async function getEmployeeById(empId) {
  try {
    const response = await $.ajax({
      url: "http://localhost:8080/LeaveManagementSystem/AdminServlet",
      type: "GET",
      data: { action: "getEmployeeById", id: empId },
      dataType: "json",
    });

    if (!response.success || !response.data) {
      showToast({
        heading: "Error",
        text: "Employee not found",
        icon: "error",
      });
      return null;
    }

    return response.data;
  } catch (error) {
    console.error("Error fetching employee data:", error);
    showToast({
      heading: "Error",
      text: "Failed to fetch employee data.",
      icon: "error",
    });
    return null;
  }
}
    
  async function fetchDepartments() {
    try {
      const response = await $.ajax({
        url: "http://localhost:8080/LeaveManagementSystem/AdminServlet",
        type: "GET",
        data: { action: "getDepartments" },
        dataType: "json",
      });
      if (response.success && Array.isArray(response.data)) {
        departments = response.data;
      }
    } catch (error) {
      console.error("Error fetching departments:", error);
    }
  }

  async function fetchManagers(departmentId) {
    try {
      const response = await $.ajax({
        url: "http://localhost:8080/LeaveManagementSystem/AdminServlet",
        type: "GET",
        data: {
          action: "getManagersByDept",
          deptId: departmentId,
        },
        dataType: "json",
      });
      if (response.success && Array.isArray(response.data)) {
        managers = response.data;
      }
    } catch (error) {
      console.error("Error fetching managers:", error);
    }
  }

  async function renderFormFields(id) {
    $(id).empty();

    try {
       if (!roleFieldsCache) {
  const fields = await $.getJSON("../data/dynamic_field_data.json");
  roleFieldsCache = fields.roleField; // correct spelling
}
    //   );

      // ❌ Remove .empty() inside loop
      roleFieldsCache.forEach((field) => {
        const htmlField = createField(field);
        $(id).append(htmlField); // ✅ just append
      });

      // ✅ Append sections only once after fields
      $(id).append(`
            <div id="department-section" class="col-span-2 hidden mb-4"></div>
            <div id="manager-section" class="col-span-2 hidden mb-4"></div>
            <div id="user-registration-section" class="grid grid-cols-1 md:grid-cols-2 gap-4 col-span-2 hidden"></div>
        `);
    } catch (error) {
      console.error("Error rendering form fields:", error);
    }
  }

  async function renderEditFormFields(id) {
    $(id).empty();

    try {
      const fields = await $.getJSON("../data/dynamic_field_data.json").then(
        (data) => data.roleField
      );

      // Build base fields
      fields.forEach((field) => {
        const htmlField = createField(field);
        $(id).append(htmlField);
      });

      // Add placeholders for dependent sections
      $(id).append(`
      <div id="edit-department-section" class="col-span-2 hidden mb-4"></div>
      <div id="edit-manager-section" class="col-span-2 hidden mb-4"></div>
      <div id="edit-user-registration-section" class="grid grid-cols-1 md:grid-cols-2 gap-4 col-span-2 hidden"></div>
    `);
    } catch (error) {
      console.error("Error rendering edit form fields:", error);
    }
  }

  $(document).on("change", "input[name='role']", async function () {
    const selectedRole = $(this).val();
    console.log("Selected Role:", selectedRole);
    $("#department-section, #manager-section, #user-registration-section")
      .addClass("hidden")
      .empty();

    if (selectedRole === "MANAGER" || selectedRole === "EMPLOYEE") {
      await fetchDepartments();

      if (departments.length > 0) {
        let deptOptions = departments
          .map((d) => `<option value="${d.id}">${d.name}</option>`)
          .join("");
        $("#department-section")
          .html(
            `
                    <label class="block  mb-1">Select Department <span class="text-red-500">*</span></label>
                    <select id="department" name ='departmentId' class="border border-gray-300 rounded-md p-2 w-full">
                        <option value="">--Select Department--</option>
                        ${deptOptions}
                    </select>
                `
          )
          .removeClass("hidden");
      }
    } else {
      console.log("Show user registration fields for MANAGER");
      showUserRegistrationFields();
    }
  });

  $(document).on("change", "#department", async function () {
    console.log("Department changed");
    const selectedDept = $(this).val();
    const selectedRole = $("input[name='role']:checked").val();
    console.log("Selected Department:", selectedDept);
    console.log("Selected Role:", selectedRole);
    $("#manager-section, #user-registration-section")
      .addClass("hidden")
      .empty();

    if (selectedRole === "EMPLOYEE" && selectedDept) {
      await fetchManagers(selectedDept);

      if (managers.length > 0) {
        let mgrOptions = managers
          .map((m) => `<option value="${m.id}">${m.name}</option>`)
          .join("");
        $("#manager-section")
          .html(
            `
                    <label class="block  mb-1">Select Manager <span class="text-red-500">*</span></label>
                    <select id="manager" name ='managerId' class="border border-gray-300 rounded-md p-2 w-full">
                        <option value="">--Select Manager--</option>
                        ${mgrOptions}
                    </select>
                `
          )
          .removeClass("hidden");
      }
    } else if (selectedRole === "MANAGER" && selectedDept) {
      console.log("Show user registration fields for MANAGER");
      showUserRegistrationFields();
    }
  });

  $(document).on("change", "#manager", function () {
    const selectedManager = $(this).val();
    if (selectedManager) {
      showUserRegistrationFields();
    } else {
      $("#user-registration-section").addClass("hidden").empty();
    }
  });

 async function showUserRegistrationFields(targetId = "#user-registration-section") {
  try {
    const allFields = await $.getJSON("../data/dynamic_field_data.json");
    const registrationFields = allFields.userRegistrationFields || [];
    const $target = $(targetId).removeClass("hidden").empty();

    registrationFields.forEach((field) => {
      // Skip password field for edit form
      console.log(field.inputType , "11")
      if (targetId === "#edit-user-registration-section" && field.inputType === "password") return;

      const htmlField = createField(field);
      $target.append(htmlField);
    });
  } catch (error) {
    console.error("Error loading registration fields:", error);
  }
}


  $(document).on("click", "#add-employee", function () {
    $("#Employee-add-form").empty(); // Always start fresh
    $("#add-employee-Model").removeClass("hidden");
    renderFormFields("#Employee-add-form");
  });

  $(document).on("click", "#close-add-employee-Model", function () {
    $("#Employee-add-form").empty(); // clear fields
    $("#add-employee-Model").addClass("hidden");
  });

  $("#Employee-add-form").on("input change", "input", function () {
    const $input = $(this);
    validateField({ $input });
  });
  // $(document).on("submit", "#Employee-add-form", async function (e) {
  //     e.preventDefault();
  //     const data = $(this).serialize();
  //     console.log("user : " , $(this).serialize());
  //         const user = JSON.parse(sessionStorage.getItem("user"));
  //     console.log(user.id);
  //     try {
  //         $.ajax({
  //             url: `http://localhost:8080/LeaveManagementSystem/AdminServlet`,
  //             type: "POST",
  //             data: data + `&action=addUser&adminId=${user.id}`,
  //             dataType: "json",
  //             success: function (response) {
  //                 showToast({ heading: "success", text: "added successfully", icon: 'success' });
  //             },
  //             error: function () {

  //             }
  //         });
  //     }
  //     catch (error) {
  //         console.error("Error loading registration fields:", error);
  //     }

  // });

  //     $(document).on("click", ".edit-user", function () {
  //     const rowData = table.row($(this).closest("tr")).data();
  //     $("#edit-id").val(rowData.email); // or rowData.id if available
  //     $("#edit-name").val(rowData.name);
  //     $("#edit-phone").val(rowData.phone);
  //     $("#edit-employee-modal").removeClass("hidden");
  // });

  $(document).on("click", ".edit-user", async function () {
    const empId = $(this).data("id");

    try {
    //   const response = await $.ajax({
    //     url: "http://localhost:8080/LeaveManagementSystem/AdminServlet",
    //     type: "GET",
    //     data: { action: "getEmployeeById", id: empId },
    //     dataType: "json",
    //   });

    //   if (!response.success || !response.data) {
    //     showToast({
    //       heading: "Error",
    //       text: "Employee not found",
    //       icon: "error",
    //     });
    //     return;
    //   }

        const emp = await getEmployeeById(empId);

      console.log("emp : ", emp);
      $("#edit-employee-form").empty();
      $("#edit-employee-modal").removeClass("hidden");
      await renderEditFormFields("#edit-employee-form");

      // Department and Manager sections
      await fetchDepartments();
      if (emp.role === "EMPLOYEE" && emp.department_id) {
        console.log("hhhh");
        await fetchManagers(emp.department_id);
      }

      if (departments.length > 0) {
        let deptOptions = departments
          .map(
            (d) =>
              `<option value="${d.id}" ${
                d.id === emp.department_id ? "selected" : ""
              }>${d.name}</option>`
          )
          .join("");
          $("#edit-employee-form").data('id' , empId);
        $("#edit-department-section")
          .html(
            `
        <label class="block mb-1">Select Department</label>
        <select id="department" name="departmentId" class="border border-gray-300 rounded-md p-2 w-full">
          <option value="">--Select Department--</option>
          ${deptOptions}
        </select>
      `
          )
          .removeClass("hidden");

      }

      if (emp.role === "EMPLOYEE" && managers.length > 0) {
        let mgrOptions = managers
          .map(
            (m) =>
              `<option value="${m.id}" ${
                m.id === emp.manager_id ? "selected" : ""
              }>${m.name}</option>`
          )
          .join("");

        $("#edit-manager-section")
          .html(
            `
        <label class="block mb-1">Select Manager</label>
        <select id="manager" name="managerId" class="border border-gray-300 rounded-md p-2 w-full">
          <option value="">--Select Manager--</option>
          ${mgrOptions}
        </select>
      `
          )
          .removeClass("hidden");
      }

      // Registration fields
      await showUserRegistrationFields("#edit-user-registration-section");

      // $("#edit-user-registration-section div[name = password] , #edit-user-registration-section div[name = confirm-password] , #edit-user-registration-section div[name = submit] ").addClass("hidden");

      Object.entries(emp).forEach(([key, value]) => {
        // Select only input, select, textarea with the given name
        const $field = $(`#edit-employee-form [name='${key}']`).filter(
          "input, select, textarea"
        );

        if ($field.length === 0) {
          console.warn(`No field found for key: ${key}`);
          return;
        }

        if ($field.is(":radio")) {
          // Handle radio buttons
          $field.filter(`[value='${value}']`).prop("checked", true);
        } else if ($field.attr("type") === "date") {
          // Handle date fields
          const date = new Date(value);
          if (!isNaN(date)) {
            const formattedDate = date.toISOString().split("T")[0]; // YYYY-MM-DD
            $field.val(formattedDate);
          } else {
            console.error("Invalid date for key:", key, value);
          }
        } else if ($field.is("select")) {
          // Handle select dropdowns
          $field.val(value);
        } else {
          // Handle text, number, email, textarea, etc.
          $field.val(value);
        }
      });
    } catch (error) {
      console.error("Error loading employee:", error);
    }
  });

  $(document).on("click", "#cancel-edit", function () {
    $("#edit-employee-form").empty(); // clear fields too
    $("#edit-employee-modal").addClass("hidden");
  });

  $(document).on("click", "#cancel-edit", function () {
    $("#edit-employee-modal").addClass("hidden");
  });

  $(document).on("submit", "#edit-employee-form", async function (e) {
    e.preventDefault();

    const $form = $(this);
    let allValid = true;
    let warning = "";

    for (const field of $form.serializeArray()) {
      const $inputElement = $form.find(`[name="${field.name}"]`);
      const result = validateField({ $input: $inputElement });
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

    // Build JSON object from form fields
    const formDataObj = {};
    $form.serializeArray().forEach((field) => {
      formDataObj[field.name] = field.value;
    });

    const user = JSON.parse(sessionStorage.getItem("user")); // admin info
    formDataObj.action = "updateUser";
    formDataObj.adminId = user.id;
    formDataObj.id = $(this).data('id');
    console.log("formData", formDataObj);
    try {
      const response = await $.ajax({
        url: "http://localhost:8080/LeaveManagementSystem/AdminServlet",
        method: "PUT", // PUT for update
        contentType: "application/json", // important
        data: JSON.stringify(formDataObj), // send JSON
        dataType: "json",
      });

      if (response.success) {
        showToast({
          heading: "Success",
          text: response.message,
          icon: "success",
        });
        $("#edit-employee-modal").addClass("hidden");
        renderTableFields();
      } else {
        showToast({ heading: "Error", text: response.message, icon: "error" });
      }
    } catch (error) {
      console.error("Error updating employee:", error);
      showToast({
        heading: "Error",
        text: "Something went wrong.",
        icon: "error",
      });
    }
  });

  let deleteEmployeeId = null;

  // Open delete modal
  $(document).on("click", ".delete-user", function (e) {
    const rowData = table.row($(this).closest("tr")).data();
    deleteEmployeeId = $(this).data("id");
    $("#delete-confirm-modal").removeClass("hidden");
  });

  // Cancel delete
  $(document).on("click", "#cancel-delete", function () {
    $("#delete-confirm-modal").addClass("hidden");
    deleteEmployeeId = null;
  });

  // Confirm delete
  $(document).on("click", "#confirm-delete", async function () {
    if (!deleteEmployeeId) return;
    console.log(deleteEmployeeId);
    const user = JSON.parse(sessionStorage.getItem("user"));

    try {
      const response = await $.ajax({
        url: `http://localhost:8080/LeaveManagementSystem/AdminServlet?id=${deleteEmployeeId}&action=deleteUser&adminId=${user.id}`,
        method: "DELETE", // use DELETE method
        dataType: "json",
      });
      console.log(response, 12);
      if (response.success) {
        showToast({
          heading: "Success",
          text: "Employee deleted successfully",
          icon: "success",
        });
        // Remove employee from local table or re-fetch
        renderTableFields();
      } else {
        showToast({ heading: "Error", text: response.message, icon: "error" });
      }
    } catch (error) {
      console.error("Error deleting employee:", error);
      showToast({
        heading: "Error",
        text: "Something went wrong.",
        icon: "error",
      });
    } finally {
      $("#delete-confirm-modal").addClass("hidden");
      deleteEmployeeId = null;
    }
  });

  $("#Employee-add-form").on("submit", function (e) {
    e.preventDefault();

    let formData = $(this).serialize(); // Serialize form data
    const $form = $(this);
    let allValid = true;
    let warning = "";

    for (const field of $form.serializeArray()) {
      const $inputElement = $form.find(`[name="${field.name}"]`);
      const result = validateField({ $input: $inputElement });
      if (!result.valid) {
        allValid = false;
        warning = result.warning;
        break;
      }
    }
    if (allValid) {
      console.log("success");
      const user = JSON.parse(sessionStorage.getItem("user"));

      $.ajax({
        url: "http://localhost:8080/LeaveManagementSystem/AdminServlet", // Servlet URL
        method: "POST",
        data: formData + `&action=addUser&adminId=${user.id}`, // include action parameter
        dataType: "json",
        success: function (response) {
          // ResponseBO structure: {success, message, data, status}
          if (response.success) {
            showToast({
              heading: "Success",
              text: response.message,
              icon: "success",
            });
            $("#Employee-add-form")[0].reset(); // reset form
            renderTableFields();
          } else {
            showToast({
              heading: "error",
              text: response.message,
              icon: "error",
            });
          }
        },
        error: function (xhr, status, error) {
          showToast({ heading: "error", text: "error", icon: "error" });
        },
      });
    } else {
      showToast({ heading: "warning", text: warning, icon: "warning" });
    }
  });
  renderTableFields();
});
