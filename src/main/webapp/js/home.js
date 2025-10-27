
$(document).ready(function () {
  const $content = $("#content");

  function renderHome() {
    const user = JSON.parse(sessionStorage.getItem("user")) || {};

    if (!user || !user.id) {
      window.location.href = "login.html";
    }
    console.log("email" + user.role);

    if (user.role && user.role === 'EMPLOYEE') {
      const hash = window.location.hash.replace("#", "");
      if (hash) {
        navigate(hash);
        $(`#employee-sidebar a[href='#${hash}']`).addClass('bg-orange-500').removeClass('hover:bg-gray-100 dark:hover:bg-gray-700');

      } else {
        navigate("employeDashboard");
        $("#employee-sidebar a[href='#employeDashboard']").addClass('bg-orange-500').removeClass('hover:bg-gray-100 dark:hover:bg-gray-700');
      }
      $("#employee-sidebar").removeClass("hidden");
    }
    else if (user.role && user.role === 'MANAGER') {
      const hash = window.location.hash.replace("#", "");
      if (hash) {
        navigate(hash);
        $(`#manager-sidebar a[href='#${hash}']`).addClass('bg-orange-500').removeClass('hover:bg-gray-100 dark:hover:bg-gray-700');

      } else {
        navigate("managerDashboard");
        $("#manager-sidebar a[href='#managerDashboard']").addClass('bg-orange-500').removeClass('hover:bg-gray-100 dark:hover:bg-gray-700');
      }
      $("#manager-sidebar").removeClass("hidden");
    }
    else if (user.role && user.role === 'ADMIN') {
      const hash = window.location.hash.replace("#", "");
      if (hash) {
        navigate(hash);
        $(`#admin-sidebar a[href='#${hash}']`).addClass('bg-orange-500').removeClass('hover:bg-gray-100 dark:hover:bg-gray-700');

      } else {
        navigate("adminDashboard");
        $("#admin-sidebar a[href='#adminDashboard']").addClass('bg-orange-500').removeClass('hover:bg-gray-100 dark:hover:bg-gray-700');
      }
      $("#admin-sidebar").removeClass("hidden");
      console.log("admin");
    }
    $("#mail").text(user.email);
    $("#email").text(user.email);
  }

  function navigate(path) {
    $.get(path + ".html", function (data) {
      console.log("hello");
      $content.html(data);
      window.location.hash = path;
    });
  }

  $("a[data-link]").on("click", function (e) {
    e.preventDefault();
    const path = $(this).attr("href").replace("#", "");
    $('#logo-sidebar a').removeClass('bg-orange-500').addClass('hover:bg-gray-100 dark:hover:bg-gray-700');
    $(this).addClass('bg-orange-500').removeClass('hover:bg-gray-100 dark:hover:bg-gray-700');
    console.log(path);
    navigate(path);

  });



  $("[data-drawer-toggle]").on("click", function () {
    const target = $(this).attr("data-drawer-target");
    $("#" + target).toggleClass("-translate-x-full");
  });


  $("[data-dropdown-toggle]").on("click", function (e) {
    e.stopPropagation();
    const target = $(this).attr("data-dropdown-toggle");
    $("#" + target).toggleClass("hidden");
  });


  $(document).on("click", function (e) {
    if (!$(e.target).closest("[data-dropdown-toggle], [id^='dropdown-']").length) {
      $("[id^='dropdown-']").addClass("hidden");
    }
  });

  $("#logout").on("click", function (e) {
    e.preventDefault();
    sessionStorage.removeItem("user");
    window.location.href = "login.html";
  });

  renderHome();
});











