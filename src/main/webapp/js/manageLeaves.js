$(document).ready(function () {
    let requests = [];


    const table = $("#leaves").DataTable({
        data: [],
        columns: [
            { title: "Email", data: "email" },
            { title: "Name", data: "name" },
            { title: "Start Date", data: "start_date" },
            { title: "End Date", data: "end_date" },
            { title: "total days", data: "total_days" },
            { title: "Leave Type", data: "leave_type" },
            { title: "Reason", data: "reason" },
            { title: "Status", data: "status" },
            { title: "View Details", data: "view_details" },
            { title: "Approve", data: "approve" },
            { title: "Reject", data: "reject" },
        ]
    });


    async function renderTableFields() {
        const user = JSON.parse(sessionStorage.getItem("user"));
        try {
            const response = await $.ajax({
                url: `http://localhost:8080/LeaveManagementSystem/ManagerServlet`,
                type: "GET",
                data: {
                    action: 'getLeaveRequests',
                    manager_id: user.id
                },
                dataType: "json"
            });

            console.log(response);
            requests = response;

            if (requests && requests.success && Array.isArray(requests.data) && requests.data.length > 0) {
                table.clear();
                requests.data.forEach((request) => {

                    table.row.add({
                        email: request.email ? request.email : 'N/A',
                        name: request.employeeName ? request.employeeName : 'N/A',
                        start_date: request.startDate ? request.startDate : 'N/A',
                        end_date: request.endDate ? request.endDate : 'N/A',
                        total_days: request.totalDays ? request.totalDays : 'N/A',
                        leave_type: request.leaveType ? request.leaveType : 'N/A',
                        reason: request.reason ? request.reason : 'N/A',
                        status:
                            request.status === 'Pending'
                                ? `<p class='text-blue-500'>${request.status}</p>`
                                : request.status === 'Rejected'
                                    ? `<p class='text-red-500'>${request.status}</p>`
                                    : `<p class='text-green-500'>${request.status}</p>`,
                        view_details: `
                            <button type="button" title="View Details" 
                                data-id="${request.id}" 
                                class="request-view-details w-full text-black border border-gray-300 rounded-md bg-yellow-500 py-2 hover:bg-yellow-700">
                                View Details
                            </button>`,
                        approve: `
                            <div flex flex-row gap-2>
                           
                          <button type="button" class="approve w-full border border-gray-300 rounded-md py-2 text-black 
                          ${request.status === 'Approved' ? 'cursor-not-allowed bg-gray-400' : 'bg-green-500 hover:bg-green-700'}"
                         ${request.status === 'Approved' ? 'disabled' : ''}
                            data-id="${request.id}" 
                            data-email="${request.email}"
                            data-days='${request.totalDays}'
                            >
                            Approve
                          </button>
                        
                            </div>`,
                        reject: `
                         <div flex flex-row gap-2> 
                        <button type="button" class="reject w-full border border-gray-300 rounded-md py-2 text-black 
                          ${request.status === 'Rejected' ? 'cursor-not-allowed bg-gray-400' : 'bg-red-500 hover:bg-red-700'}"
                         ${request.status === 'Rejected' ? 'disabled' : ''}
                         data-id="${request.id}" 
                            data-email="${request.email}"
                            data-days='${request.totalDays}'
                            >
                            Reject
                          </button>
                          </div>`
                    });
                });
                table.draw();
            }

        } catch (error) {
            showToast({heading : 'Error', text : 'Failed to load leave requests.', icon : 'error'});
        }
    }
    
    function showConfirmationModal(action, leaveId, empEmail , days) {
        console.log(days);
        const message =
            action === "approveRequest"
                ? "Are you sure you want to approve this leave request?"
                : "Are you sure you want to reject this leave request?";

        $("#modelContent").html(`<h2 class="text-xl font-semibold mb-4">${message}</h2>`);
        $("#confirmUpdate").data("id", leaveId);
        $("#confirmUpdate").data("email", empEmail);
        $("#confirmUpdate").data("action", action);
        $("#confirmUpdate").data("days", days);
        $("#confirmModal").removeClass("hidden");
    }

    async function takeAction(action, leaveId, empEmail, description = "" , days = 0) {
        console.log("days" , days);
        const user = JSON.parse(sessionStorage.getItem("user"));
        try {
            const response = await $.ajax({
                url: `http://localhost:8080/LeaveManagementSystem/ManagerServlet`,
                type: "PUT",
                contentType: "application/json",
                data: JSON.stringify({
                    action,
                    leaveId,
                    employeeEmail: empEmail,
                    description,
                    managerId: user.id,
                    totalDays : days,
                }),
                dataType: "json"
            });

            if (response.success) {
                showToast({heading : 'Success', text : `Leave ${action === "approveRequest" ? "approved" : "rejected"} successfully!`, icon : 'success'});
                renderTableFields();
                $("#details-pannel").addClass("translate-x-full");
            } else {
                showToast({heading: 'Error', text : response.message || 'Something went wrong!', icon : 'error'});
            }
        } catch (error) {
            console.error(error);
            showToast({heading : 'Error', text : 'Failed to take action on leave request.', icon : 'error'});
        } finally {
            $("#confirmModal").addClass("hidden");
        }
    }

    $(document).on("click", ".approve, .reject", function () {
        const leaveId = $(this).data("id");
        const empEmail = $(this).data("email");
        const action = $(this).hasClass("approve") ? "approveRequest" : "rejectRequest";
        const days = $(this).data("days");
        console.log(leaveId, empEmail, action , days);
        showConfirmationModal(action, leaveId, empEmail , days);
    });


    $(document).on("click", ".request-view-details", function (e) {
      e.stopPropagation();

  const $panel = $("#details-pannel");

  // Open the sidebar
  if ($panel.hasClass("translate-x-full")) {
    $panel.removeClass("translate-x-full");
  }

  console.log("hhhh");

  const id = $(this).data("id");
  const details = requests.data.find(data => data.id === id);

       if (details) {
    $("#details-pannel").html(`
        <div class="p-6 bg-white dark:bg-gray-800 rounded-lg shadow-md text-gray-900 dark:text-gray-100 space-y-6">
            <h2 class="text-xl font-semibold mb-4 border-b border-gray-300 dark:border-gray-700 pb-2">
                Employee Details
            </h2>

            <div class="grid grid-cols-1 md:grid-cols-2 gap-4">
                <p><span class="font-medium">Employee Name:</span> <span class="text-orange-500">${details.employeeName}</span></p>
                <p><span class="font-medium">Email:</span> <span class="text-orange-500">${details.email}</span></p>

                <p><span class="font-medium">Department:</span> <span class="text-orange-500">${details.departmentName}</span></p>
                <p><span class="font-medium">Leave Type:</span> <span class="text-orange-500">${details.leaveType}</span></p>

                <p><span class="font-medium">Start Date:</span> <span class="text-orange-500">${details.startDate}</span></p>
                <p><span class="font-medium">End Date:</span> <span class="text-orange-500">${details.endDate}</span></p>

                <p><span class="font-medium">Total Days:</span> <span class="text-orange-500">${details.totalDays}</span></p>
                <p><span class="font-medium">Balance Leave:</span> <span class="text-orange-500">${details.balanceLeave}</span></p>

                <p><span class="font-medium">Reason:</span> <span class="text-orange-500">${details.reason}</span></p>
                <p><span class="font-medium">Status:</span> <span class="text-orange-500">${details.status}</span></p>
            </div>

            <div class="space-y-4">
                <div>
                    <label class="block font-semibold mb-1">Select Action:</label>
                    <select id="manager-action" class="border border-gray-300 dark:border-gray-600 w-full p-2 rounded-md bg-white dark:bg-gray-700 text-gray-900 dark:text-gray-100">
                        <option value="">-- Select --</option>
                        <option value="approveRequest">Approve</option>
                        <option value="rejectRequest">Reject</option>
                    </select>
                </div>

                <div>
                    <label class="block font-semibold mb-1">Manager Description:</label>
                    <textarea id="manager-description" rows="3" class="border border-gray-300 dark:border-gray-600 w-full p-2 rounded-md bg-white dark:bg-gray-700 text-gray-900 dark:text-gray-100"></textarea>
                </div>

                <div class="flex justify-center">
                    <button id="take-action-btn" 
                        data-id="${details.id}" 
                        data-email="${details.email}"
                        data-days='${details.totalDays}'
                        class="px-4 py-2 bg-orange-500 hover:bg-orange-700 text-white font-semibold rounded-md shadow-md transition duration-200">
                        Take Action
                    </button>
                </div>
            </div>
        </div>
    `);
}

    });

$(document).on("click", function (e) {
  if (!$(e.target).closest("#details-pannel, .request-view-details").length) {
    $("#details-pannel").addClass("translate-x-full");
  }
});


    $(document).on("click", "#take-action-btn", function () {
        const action = $("#manager-action").val();
        const leaveId = $(this).data("id");
        const empEmail = $(this).data("email");
        const description = $("#manager-description").val().trim();
        const days = $(this).data("days");
        if (!action) {
            showToast({heading : 'Warning', text : 'Please select an action (Approve or Reject).', icon : 'warning'});
            return;
        }
        $("#confirmUpdate").data("description", description);
        showConfirmationModal(action, leaveId, empEmail , days);
        // if (action === "approveRequest") {
        //     $("#modelContent").html(`<h2 class="text-xl font-semibold mb-4">Are you confirm to approve this leave request?</h2>`);
        // }
        // else if (action === "rejectRequest") {
        //     $("#modelContent").html(`<h2 class="text-xl font-semibold mb-4">Are you confirm to reject this leave request?</h2>`);
        // }
        // $('#confirmUpdate').data('id', leaveId);
        // $('#confirmUpdate').data('email', empEmail);
        // $("#confirmModal").removeClass("hidden");
    });

    $(document).on("click", "#cancelUpdate", function () {
        $("#confirmModal").addClass("hidden");
    });

    $(document).on("click", "#confirmUpdate", async function () {
        const leaveId = $(this).data("id");
        const empEmail = $(this).data("email");
        const action = $(this).data("action");
        const description = $("#manager-description").val()?.trim() || $(this).data("description") || "";
        const days = $(this).data("days");
        takeAction(action, leaveId, empEmail, description , days);
    });

    renderTableFields();
});