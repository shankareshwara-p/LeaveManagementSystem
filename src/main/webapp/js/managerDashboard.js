$(document).ready(function() {

    // Initialize FullCalendar
    $('#managerCalendar').fullCalendar({
        header: {
            left: 'prev,next today',
            center: 'title',
            right: 'month,agendaWeek,listWeek'
        },
        defaultDate: moment().format("YYYY-MM-DD"),
        eventLimit: true,
        events: fetchManagerLeaves,
        eventRender: function(event, element) {
            if (event.status === 'Pending') {
                element.css('background-color', 'orange');
            } else if (event.status === 'Approved') {
                element.css('background-color', 'green');
            } else if (event.status === 'Rejected') {
                element.css('background-color', 'red');
            }

            element.attr('title', 'Employee: ' + event.employeeEmail);
        }
    });

    // Fetch stats and events
    function fetchManagerLeaves(start, end, timezone, callback) {

        const user = JSON.parse(sessionStorage.getItem("user"));

        $.ajax({
            url: 'http://localhost:8080/LeaveManagementSystem/ManagerServlet', 
            type: 'GET',
            dataType: 'json',
            data : {
                action: 'getEmpLeaveRqWithFilterByManagerId',
                manager_id: user.id,
                pending: $('#pending').is(':checked'),
                approved: $('#approved').is(':checked'),
                rejected: $('#rejected').is(':checked')
                
            },
            success: function(response) {
                
                
                console.log(response);
               var events = response?.data?.map(function (leave) {
                    return {
                        id: leave.id,
                        title: leave.email + '-' + leave.status,
                        start: leave.start_date,
                        end: leave.end_date,
                        status: leave.status,
                        totalDays: leave.totalDays
                    };
                });
                

                callback(events);
            },
            error: function() {
                alert('Failed to fetch manager leave events.');
            }
        });
    }

   
    $('.filterStatus').change(function() {
        $('#managerCalendar').fullCalendar('refetchEvents');
    });



    function fetchEmployeesCount() {
        const user = JSON.parse(sessionStorage.getItem("user"));
         $.ajax({
            url: 'http://localhost:8080/LeaveManagementSystem/ManagerServlet', 
            type: 'GET',
            dataType: 'json',
            data : {
                action: 'getMyEmployeesCount',
                manager_id: user.id
                
            },
            success: function(response) {
                console.log(response.data);
                if(response && response.data){
                    $('#employeeCount').text(response.data);
                }
            }
        });
                
    }
    function fetchTotalLeaveCount() {
        const user = JSON.parse(sessionStorage.getItem("user"));
         $.ajax({
            url: 'http://localhost:8080/LeaveManagementSystem/ManagerServlet', 
            type: 'GET',
            dataType: 'json',
            data : {
                action: 'getLeaveRequestCount',
                manager_id: user.id
                
            },
            success: function(response) {
                console.log(response.data);
                if(response && response.data){
                    $('#totalRequests').text(response.data);
                }
            }
        });
                
    }
    function fetchPendingLeaveCount() {
        const user = JSON.parse(sessionStorage.getItem("user"));
         $.ajax({
            url: 'http://localhost:8080/LeaveManagementSystem/ManagerServlet', 
            type: 'GET',
            dataType: 'json',
            data : {
                action: 'getPendingLeaveCount',
                manager_id: user.id
                
            },
            success: function(response) {
                console.log(response.data);
                if(response && response.data){
                    $('#pendingRequests').text(response.data);
                }
            }
        });
                
    }
    function fetchApprovedLeaveCount() {
        const user = JSON.parse(sessionStorage.getItem("user"));
         $.ajax({
            url: 'http://localhost:8080/LeaveManagementSystem/ManagerServlet', 
            type: 'GET',
            dataType: 'json',
            data : {
                action: 'getApprovedLeaveCount',
                manager_id: user.id
                
            },
            success: function(response) {
                console.log(response.data);
                if(response && response.data){
                    $('#approvedRequests').text(response.data);
                }
            }
        });
                
    }
     function fetchRejectedLeaveCount() {
        const user = JSON.parse(sessionStorage.getItem("user"));
         $.ajax({
            url: 'http://localhost:8080/LeaveManagementSystem/ManagerServlet', 
            type: 'GET',
            dataType: 'json',
            data : {
                action: 'getRejectedLeaveCount',
                manager_id: user.id
                
            },
            success: function(response) {
                console.log(response.data);
                if(response && response.data){
                    $('#rejectedRequests').text(response.data);
                }
            }
        });
                
    }
    fetchEmployeesCount();
    fetchTotalLeaveCount();
    fetchPendingLeaveCount();
    fetchApprovedLeaveCount();
    fetchRejectedLeaveCount();
});