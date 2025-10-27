
// import { validateField } from "../utils/validateFieldUtil.js";
$(document).ready(function () {

    function renderProfile() {
        const employee = JSON.parse(sessionStorage.getItem("user")) || {};
        $(".profile-container").html(`
 <div class="space-y-4">
 <p><strong>Name:</strong> ${employee.name}</p>  <p><strong>Email:</strong> ${employee.email}</p>
 <p><strong>Phone:</strong> ${employee.phone}</p>
 <p><strong>City:</strong> ${employee.city}</p>
 <p><strong>Country:</strong> ${employee.country}</p>
 <p><strong>Date of Birth:</strong> ${employee.dob}</p>
 <p><strong>Address:</strong> ${employee.address}</p>
<p><strong>Gender:</strong> ${employee.gender}</p>

  <div class="flex space-x-4 mt-6">
<button id="editProfile" class="bg-orange-600 text-white px-4 py-2 rounded">Edit</button>
    <button id="changePassword" class="bg-red-400 text-white px-4 py-2 rounded">Change Password</button>
 </div>
 </div>
 `);
    }
    //-------------
    // function renderProfile() {
    //     const employee = JSON.parse(sessionStorage.getItem("user")) || {};
    //     $(".profile-container").html(`
    //   <div class="space-y-4">
    //     <p><strong>Name:</strong> ${employee.name}</p>
    //     <p><strong>Email:</strong> ${employee.email}</p>
    //     <p><strong>Phone:</strong> ${employee.phone}</p>
    //     <p><strong>City:</strong> ${employee.city}</p>
    //     <p><strong>Country:</strong> ${employee.country}</p>
    //     <p><strong>date of birth :</strong> ${employee.dob}</p>
    //     <p><strong>address:</strong> ${employee.address}</p>
    //     <p><strong>gender:</strong> ${employee.gender}</p>
    //     <div class="flex space-x-4 mt-6">
    //       <button id="editProfile" class="bg-blue-500 text-white px-4 py-2 rounded">Edit</button>
    //       <button id="changePassword" class="bg-yellow-500 text-white px-4 py-2 rounded">Change Password</button>
    //     </div>
    //   </div>
    // `);
    // }

    renderProfile();


    $(document).on("click", "#editProfile", function () {
        const employee = JSON.parse(sessionStorage.getItem("user")) || {};


        let dobValue = '';
    if (employee.dob) {
        const date = new Date(employee.dob);
        const month = (date.getMonth() + 1).toString().padStart(2, '0');
        const day = date.getDate().toString().padStart(2, '0');
        dobValue = `${date.getFullYear()}-${month}-${day}`;
    }
    const genderOptions = ["Male", "Female", "Others"];

       $(".profile-container").html(`
  <form id="editForm" class="space-y-4">
    <div>
      <label class="block mb-2 font-semibold" for="editName">Name <span class="text-red-500">*</span> :</label>
      <input type="text" id="editName" name="name" value="${employee.name}" class="w-full border p-2 rounded" required />
                  <p id="warning" class="text-red-500"></p>

      </div>
    <div>
      <label class="block mb-2 font-semibold" for="editEmail">Email:</label>
      <input type="email" id="editEmail" name="email" value="${employee.email}" class="w-full border p-2 rounded bg-gray-200" disabled />
               <p id="warning" class="text-red-500"></p>

      </div>
    <div>
      <label class="block mb-2 font-semibold" for="editPhone">Phone <span class="text-red-500">*</span> :</label>
      <input type="number" id="editPhone" name="phone" value="${employee.phone}" class="w-full border p-2 rounded" required />
               <p id="warning" class="text-red-500"></p>

      </div>
    <div>
      <label class="block mb-2 font-semibold" for="editCity">City <span class="text-red-500">*</span> :</label>
      <input type="text" id="editCity" name="city" value="${employee.city}" class="w-full border p-2 rounded" required />
               <p id="warning" class="text-red-500"></p>

      </div>
    <div>
      <label class="block mb-2 font-semibold" for="editCountry">Country <span class="text-red-500">*</span> :</label>
      <input type="text" id="editCountry" name="country" value="${employee.country}" class="w-full border p-2 rounded" required />
                <p id="warning" class="text-red-500"></p>

      </div>
    <div>
      <label class="block mb-2 font-semibold" for="editDob">Date of Birth <span class="text-red-500">*</span> :</label>
      <input type="date" id="editDob" name="dob" value="${dobValue}" class="w-full border p-2 rounded" required />
               <p id="warning" class="text-red-500"></p>

      </div>
    <div>
      <label class="block mb-2 font-semibold" for="editAddress">Address <span class="text-red-500">*</span> :</label>
      <input type="text" id="editAddress" name="address" value="${employee.address}" class="w-full border p-2 rounded" required />
              <p id="warning" class="text-red-500"></p>

      </div>
    <div>
      <label class="block mb-2 font-semibold" for="editGender">Gender :</label>
      <select id="editGender" name="gender" class="w-full border p-2 rounded" required>
        ${genderOptions.map(g => `
          <option value="${g}" ${employee.gender === g ? "selected" : ""}>${g}</option>
        `).join('')}
      </select>
                <p id="warning" class="text-red-500"></p>

      </div>
    <div class="flex justify-end space-x-4 mt-4">
      <button type="button" id="cancelEdit" class="bg-gray-400 text-white px-4 py-2 rounded">Cancel</button>
      <button type="submit" class="bg-green-600 text-white px-4 py-2 rounded">Save</button>
    </div>
  </form>
`);

    });


    $(document).on("click", "#cancelEdit", function () {
        renderProfile();
    });


   $(document).on('input change', '#editForm input, #editForm select', function () {
  const $input = $(this);
  validateField({ $input });
});

  $(document).on("submit", "#editForm", async function (e) {
  e.preventDefault();

  const $form = $(this);
  let allValid = true;
  let warning = '';

  for (const field of $form.serializeArray()) {
    const $inputElement = $form.find(`[name="${field.name}"]`);
    const result = validateField({ $input: $inputElement });
    if (!result.valid) {
      allValid = false;
      warning = result.warning;
      break;
    }
  }

  if(allValid){
   const user = JSON.parse(sessionStorage.getItem("user"));

     const payload = {
            id: user.id,
            name: $("#editName").val().trim(),
            phone: $("#editPhone").val().trim(),
            city: $("#editCity").val().trim(),
            country: $("#editCountry").val().trim(),
            dob: $("#editDob").val(),
            address: $("#editAddress").val().trim(),
            gender: $("#editGender").val(),
            action: "updateProfile",
            
        };


    try {
        const response = await $.ajax({
            url: "http://localhost:8080/LeaveManagementSystem/ProfileServlet", // change this URL to your servlet
            method: "PUT",
            contentType: "application/json",
            data: JSON.stringify(payload),
            dataType: "json"
        });

        if (response.success) {
            $.toast({
                heading: "Success",
                text: response.message || "profile edited successfully!",
                icon: "success",
                position: "top-right",
            });
            $("#passwordModal").addClass("hidden");
            $("#passwordForm")[0].reset();
             renderProfile();
        } else {
            $.toast({
                heading: "Error",
                text: response.message || "Failed to edit profile",
                icon: "error",
                position: "top-right",
            });
        }

    } catch (error) {
        console.error("Error editing profile:", error);
        $.toast({
            heading: "Error",
            text: "Server error occurred",
            icon: "error",
            position: "top-right",
        });
    }
} else {
        $.toast({
            heading: 'Wrong',
            text: warning,
           position: "top-right",
            stack: false,
            icon: 'error',
            textAlign: 'center',
        });
    }



  
//   renderProfile();
});



    $(document).on("click", "#changePassword", function () {
        $("#passwordModal").removeClass("hidden");
    });


    $("#cancelPassword").click(function () {
        $("#passwordModal").addClass("hidden");
        $("#passwordForm")[0].reset();
    });

    $('#passwordForm').on('input change', 'input', function () {
        const $input = $(this);
        validateField({ $input });
    });

   $("#passwordForm").submit(async function (e) {
   e.preventDefault();

    const $form = $(this);
    let allValid = true;
    let warning = '';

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
          const user = JSON.parse(sessionStorage.getItem("user"));

    const current = $("#currentPassword").val();
    const newPass = $("#password").val();
    const confirm = $("#confirm-password").val();

    // if (newPass !== confirm) {
    //     $.toast({
    //         heading: "Error",
    //         text: "New passwords do not match!",
    //         icon: "error",
    //         position: "top-right",
    //     });
    //     return;
    // }

    // Prepare JSON payload
    const payload = {
        currentPassword: current,
        newPassword: newPass,
        action: "changePassword",
        userId : user.id,

    };

    try {
        const response = await $.ajax({
            url: "http://localhost:8080/LeaveManagementSystem/ProfileServlet", // change this URL to your servlet
            method: "PUT",
            contentType: "application/json",
            data: JSON.stringify(payload),
            dataType: "json"
        });

        if (response.success) {
            $.toast({
                heading: "Success",
                text: response.message || "Password changed successfully!",
                icon: "success",
                position: "top-right",
            });
            $("#passwordModal").addClass("hidden");
            $("#passwordForm")[0].reset();
        } else {
            $.toast({
                heading: "Error",
                text: response.message || "Failed to change password",
                icon: "error",
                position: "top-right",
            });
        }

    } catch (error) {
        console.error("Error changing password:", error);
        $.toast({
            heading: "Error",
            text: "Server error occurred",
            icon: "error",
            position: "top-right",
        });
    }
} else {
        $.toast({
            heading: 'Wrong',
            text: warning,
           position: "top-right",
            stack: false,
            icon: 'error',
            textAlign: 'center',
        });
    }
});

});