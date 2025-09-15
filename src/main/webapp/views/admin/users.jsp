<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="fn" uri="jakarta.tags.functions" %>
<!DOCTYPE html>
<html lang="vi">
<head>
  <meta charset="UTF-8"/>
  <title>Quản lý User - Admin</title>
  <style>
    .btn{display:inline-block;padding:8px 12px;border-radius:6px;text-decoration:none;font-weight:600;border:2px solid #66bb6a}
    .btn-primary{background:#2e7d32;color:#fff}
    .btn-outline{background:#fff;color:#66bb6a}
    .btn-group{display:inline-flex;gap:10px;vertical-align:middle;margin-left:8px}
    .thumb{height:40px;border-radius:4px}
  </style>
</head>
<body>
<table align="center" width="95%" cellpadding="0" cellspacing="0" border="0">
  <tr><td height="12"></td></tr>
  <tr>
    <td>
      <h2>Quản lý User (Admin)
        <span class="btn-group">
          <a class="btn btn-outline" href="${pageContext.request.contextPath}/admin/category">Quản lý Danh mục</a>
          <a class="btn btn-outline" href="${pageContext.request.contextPath}/admin/video">Quản lý Video</a>
        </span>
      </h2>

      <table width="100%" cellpadding="8" cellspacing="0" border="0">
        <tr valign="top">
          <!-- Danh sách + Tìm kiếm -->
          <td width="66%">
            <form method="get" action="${pageContext.request.contextPath}/admin/user">
              <table cellpadding="6" cellspacing="0" border="0">
                <tr>
                  <td>Tìm kiếm</td>
                  <td><input type="text" name="q" value="${param.q}" placeholder="Nhập username hoặc họ tên"/></td>
                  <td><input type="submit" value="Tìm"/></td>
                  <td><a href="${pageContext.request.contextPath}/admin/user">Xóa lọc</a></td>
                </tr>
              </table>
            </form>

            <table width="100%" cellpadding="10" cellspacing="0" border="1" bordercolor="#c8e6c9">
              <tr bgcolor="#e8f5e9"><td><b>Danh sách người dùng</b></td></tr>
              <tr>
                <td>
                  <table width="100%" cellpadding="8" cellspacing="0" border="1" bordercolor="#e0e0e0">
                    <thead>
                      <tr bgcolor="#f1f8e9">
                        <th align="left">ID</th>
                        <th align="left">Username</th>
                        <th align="left">Họ tên</th>
                        <th align="left">Điện thoại</th>
                        <th align="center">Ảnh</th>
                        <th align="left">Role</th>
                        <th align="left">Hành động</th>
                      </tr>
                    </thead>
                    <tbody>
                      <c:forEach var="u" items="${users}">
                        <tr>
                          <td>${u.userId}</td>
                          <td><c:out value="${u.username}"/></td>
                          <td><c:out value="${u.fullName}"/></td>
                          <td><c:out value="${u.phone}"/></td>
                          <td align="center">
                            <c:choose>
                              <c:when test="${not empty u.image}">
                                <c:choose>
                                  <c:when test="${fn:startsWith(u.image, '/')}">
                                    <img class="thumb" src="${pageContext.request.contextPath}${u.image}" alt="avatar"/>
                                  </c:when>
                                  <c:otherwise>
                                    <img class="thumb" src="${u.image}" alt="avatar"/>
                                  </c:otherwise>
                                </c:choose>
                              </c:when>
                              <c:otherwise>-</c:otherwise>
                            </c:choose>
                          </td>
                          <td>
                            <c:choose>
                              <c:when test="${u.roleId == 3}">Admin</c:when>
                              <c:when test="${u.roleId == 2}">Manager</c:when>
                              <c:otherwise>User</c:otherwise>
                            </c:choose>
                          </td>
                          <td>
                            <a href="${pageContext.request.contextPath}/admin/user/edit?id=${u.userId}">Cập nhật</a>
                            &nbsp;|&nbsp;
                            <a href="${pageContext.request.contextPath}/admin/user/delete?id=${u.userId}"
                               onclick="return confirm('Xóa người dùng này?')">Xóa</a>
                          </td>
                        </tr>
                      </c:forEach>
                    </tbody>
                  </table>
                </td>
              </tr>
            </table>
          </td>

          <!-- Form tạo/cập nhật -->
          <td width="34%">
            <table width="100%" cellpadding="10" cellspacing="0" border="1" bordercolor="#c8e6c9">
              <tr bgcolor="#e8f5e9"><td><b><c:if test="${empty userItem}">Thêm user</c:if><c:if test="${not empty userItem}">Cập nhật user</c:if></b></td></tr>
              <tr>
                <td>
                  <c:set var="isEdit" value="${not empty userItem}"/>
                  <form method="post" enctype="multipart/form-data" action="${pageContext.request.contextPath}<c:out value='${isEdit ? "/admin/user/update" : "/admin/user/create"}'/>">
                    <c:if test="${isEdit}"><input type="hidden" name="id" value="${userItem.userId}"/></c:if>
                    <table width="100%" cellpadding="6" cellspacing="0" border="0">
                      <tr><td>Username</td></tr>
                      <tr><td><input type="text" name="username" value="<c:out value='${isEdit ? userItem.username : ""}'/>" required/></td></tr>

                      <tr><td>Mật khẩu</td></tr>
                      <tr><td><input type="password" name="password" placeholder="<c:out value='${isEdit ? "(để trống nếu không đổi)" : ""}'/>"/></td></tr>

                      <tr><td>Họ tên</td></tr>
                      <tr><td><input type="text" name="fullName" value="<c:out value='${isEdit ? userItem.fullName : ""}'/>"/></td></tr>

                      <tr><td>Điện thoại</td></tr>
                      <tr><td><input type="text" name="phone" value="<c:out value='${isEdit ? userItem.phone : ""}'/>"/></td></tr>

                      <tr><td>Role (1-user, 2-manager, 3-admin)</td></tr>
                      <tr><td>
                        <select name="roleId">
                          <c:set var="rid" value="${isEdit ? userItem.roleId : 1}"/>
                          <option value="1" <c:if test='${rid == 1}'>selected</c:if>>1 - user</option>
                          <option value="2" <c:if test='${rid == 2}'>selected</c:if>>2 - manager</option>
                          <option value="3" <c:if test='${rid == 3}'>selected</c:if>>3 - admin</option>
                        </select>
                      </td></tr>

                      <tr><td>Ảnh đại diện (URL - tùy chọn)</td></tr>
                      <tr><td><input type="text" name="image" value="<c:out value='${isEdit ? userItem.image : ""}'/>"/></td></tr>

                      <tr><td>Hoặc tải ảnh</td></tr>
                      <tr><td><input type="file" name="imageFile" accept="image/*"/></td></tr>

                      <tr>
                        <td align="center">
                          <table cellpadding="8" cellspacing="0" border="0">
                            <tr>
                              <td bgcolor="#2e7d32" align="center"><input type="submit" value="Submit"></td>
                              <c:if test="${isEdit}"><td><a href="${pageContext.request.contextPath}/admin/user">Hủy</a></td></c:if>
                            </tr>
                          </table>
                        </td>
                      </tr>
                    </table>
                  </form>
                </td>
              </tr>
            </table>
          </td>
        </tr>
      </table>
    </td>
  </tr>
</table>
</body>
</html>