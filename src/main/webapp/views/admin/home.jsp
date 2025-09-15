<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<!DOCTYPE html>
<html lang="vi">
<head>
    <meta charset="UTF-8"/>
    <title>Home - Admin</title>
    <style>
      .btn{display:inline-block;padding:10px 16px;border-radius:6px;text-decoration:none;font-weight:600;border:2px solid #66bb6a}
      .btn-primary{background:#66bb6a;color:#fff}
      .btn-ghost{background:#fff;color:#2e7d32}
      .btn-outline{background:#fff;color:#66bb6a}
      .btn-group{display:flex;gap:12px;flex-wrap:wrap}
    </style>
</head>
<body>
<!-- Topbar xanh lá đã được gỡ theo yêu cầu -->

<table align="center" width="90%" cellpadding="0" cellspacing="0" border="0">
  <tr><td height="16"></td></tr>
  <tr>
    <td>
      <table width="100%" cellpadding="12" cellspacing="0" border="1" bordercolor="#c8e6c9">
        <tr bgcolor="#e8f5e9"><td><b>Trang chủ - Admin</b></td></tr>
        <tr>
          <td>
            <h3>Xin chào, <c:out value="${currentUser.fullName != null ? currentUser.fullName : currentUser.username}"/> (Admin)</h3>
            <p>Chào mừng bạn đến trang chủ. Chọn chức năng quản trị:</p>
            <div class="btn-group">
              <a class="btn btn-primary" href="${pageContext.request.contextPath}/admin/category">Quản lý Danh mục</a>
              <a class="btn btn-outline" href="${pageContext.request.contextPath}/admin/video">Quản lý Video</a>
              <a class="btn btn-outline" href="${pageContext.request.contextPath}/admin/user">Quản lý User</a>
            </div>
          </td>
        </tr>
      </table>
    </td>
  </tr>
</table>
</body>
</html>