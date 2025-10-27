
$(document).ready(function () {


    $('#mycalendar').fullCalendar({
        header: {
            left: 'prev,next today',
            center: 'title',
            right: 'month,listWeek'
        },
        defaultDate: moment().format("YYYY-MM-DD"),
        eventLimit: true,
        events: fetchLeaves,
        eventRender: function (event, element) {

            if (event.status === 'Pending') {
                element.css('background-color', 'orange');
                element.css('color', 'black');
            } else if (event.status === 'Approved') {
                element.css('background-color', 'green');
                element.css('color', 'black');
            } else if (event.status === 'Rejected') {
                element.css('background-color', 'red');
                element.css('color', 'black');
            }
        }
    });


    function fetchLeaves(start, end, timezone, callback) {
        var params = {
            pending: $('#pending').is(':checked'),
            accepted: $('#approved').is(':checked'),
            rejected: $('#rejected').is(':checked')
        };
        console.log(params);
        const user = JSON.parse(sessionStorage.getItem("user"));
        $.ajax({
            url: '/LeaveManagementSystem/EmployeeServlet',
            type: 'GET',
            dataType: 'json',
            data: {
                emp_id: user.id,
                action: "getEmployeeLeaveRequestsWithFilter",
                pending: $('#pending').is(':checked'),
                approved: $('#approved').is(':checked'),
                rejected: $('#rejected').is(':checked')
            },
            success: function (response) {
                console.log(response);
                var events = response?.data?.map(function (leave) {
                    return {
                        id: leave.id,
                        title: leave.leave_name,
                        start: leave.start_date,
                        end: leave.end_date,
                        status: leave.status,
                        totalDays: leave.totalDays
                    };
                });
                callback(events);
            },
            error: function () {
                alert('Failed to fetch leave events.');
            }
        });
    }


    $('.filterStatus').change(function () {
        $('#mycalendar').fullCalendar('refetchEvents');
    });


    function fetchLeaveBalanceCount() {
        const user = JSON.parse(sessionStorage.getItem("user"));
        $.ajax({
            url: 'http://localhost:8080/LeaveManagementSystem/EmployeeServlet',
            type: 'GET',
            dataType: 'json',
            data: {
                action: 'getBalanceLeaveCount',
                emp_id: user.id

            },
            success: function (response) {
                console.log(response.data);
                if (response && response.data) {
                    $('#employeeCount').text(response.data);
                }
            }
        });

    }
    function fetchTotalLeaveCount() {
        const user = JSON.parse(sessionStorage.getItem("user"));
        $.ajax({
            url: 'http://localhost:8080/LeaveManagementSystem/EmployeeServlet',
            type: 'GET',
            dataType: 'json',
            data: {
                action: 'getLeaveRequestCount',
                emp_id: user.id

            },
            success: function (response) {
                console.log(response.data);
                if (response && response.data) {
                    $('#totalRequests').text(response.data);
                }
            }
        });

    }
    function fetchPendingLeaveCount() {
        const user = JSON.parse(sessionStorage.getItem("user"));
        $.ajax({
            url: 'http://localhost:8080/LeaveManagementSystem/EmployeeServlet',
            type: 'GET',
            dataType: 'json',
            data: {
                action: 'getPendingLeaveCount',
                emp_id: user.id

            },
            success: function (response) {
                console.log(response.data);
                if (response && response.data) {
                    $('#pendingRequests').text(response.data);
                }
            }
        });

    }
    function fetchApprovedLeaveCount() {
        const user = JSON.parse(sessionStorage.getItem("user"));
        $.ajax({
            url: 'http://localhost:8080/LeaveManagementSystem/EmployeeServlet',
            type: 'GET',
            dataType: 'json',
            data: {
                action: 'getApprovedLeaveCount',
                emp_id: user.id

            },
            success: function (response) {
                console.log(response.data);
                if (response && response.data) {
                    $('#approvedRequests').text(response.data);
                }
            }
        });

    }
    function fetchRejectedLeaveCount() {
        const user = JSON.parse(sessionStorage.getItem("user"));
        $.ajax({
            url: 'http://localhost:8080/LeaveManagementSystem/EmployeeServlet',
            type: 'GET',
            dataType: 'json',
            data: {
                action: 'getRejectedLeaveCount',
                emp_id: user.id

            },
            success: function (response) {
                console.log(response.data);
                if (response && response.data) {
                    $('#rejectedRequests').text(response.data);
                }
            }
        });

    }
    fetchLeaveBalanceCount();
    fetchTotalLeaveCount();
    fetchPendingLeaveCount();
    fetchApprovedLeaveCount();
    fetchRejectedLeaveCount();
});
