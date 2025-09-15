<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="fn" uri="jakarta.tags.functions" %>
<!DOCTYPE html>
<html lang="vi">
<head>
    <meta charset="UTF-8"/>
    <title>Video - Admin</title>
    <style>
      .btn{display:inline-block;padding:8px 12px;border-radius:6px;text-decoration:none;font-weight:600;border:2px solid #66bb6a}
      .btn-outline{background:#fff;color:#66bb6a}
      .btn-group{display:inline-flex;gap:10px;vertical-align:middle;margin-left:8px}
    </style>
</head>
<body>
<table align="center" width="95%" cellpadding="0" cellspacing="0" border="0">
  <tr><td height="12"></td></tr>
  <tr>
    <td>
      <h2>Quản lý Video (Admin)
        <span class="btn-group">
          <a class="btn btn-outline" href="${pageContext.request.contextPath}/admin/category">Quản lý Danh mục</a>
          <a class="btn btn-outline" href="${pageContext.request.contextPath}/admin/user">Quản lý User</a>
        </span>
      </h2>
      <p>Xin chào, <c:out value="${currentUser.fullName != null ? currentUser.fullName : currentUser.username}"/>. Chỉ được sửa/xóa video do bạn tạo.</p>

      <table width="100%" cellpadding="8" cellspacing="0" border="0">
        <tr valign="top">
          <!-- Danh sách + Tìm kiếm -->
          <td width="66%">
            <form method="get" action="${pageContext.request.contextPath}/admin/video">
              <table cellpadding="6" cellspacing="0" border="0">
                <tr>
                  <td>Tìm kiếm</td>
                  <td><input type="text" name="q" value="${param.q}" placeholder="Nhập tiêu đề hoặc mô tả"/></td>
                  <td><input type="submit" value="Tìm"/></td>
                  <td><a href="${pageContext.request.contextPath}/admin/video">Xóa lọc</a></td>
                </tr>
              </table>
            </form>

            <table width="100%" cellpadding="10" cellspacing="0" border="1" bordercolor="#c8e6c9">
              <tr bgcolor="#e8f5e9"><td><b>Danh sách video</b></td></tr>
              <tr>
                <td>
                  <table width="100%" cellpadding="8" cellspacing="0" border="1" bordercolor="#e0e0e0">
                    <thead>
                      <tr bgcolor="#f1f8e9">
                        <th align="left">ID</th>
                        <th align="left">Tiêu đề</th>
                        <th align="left">Danh mục</th>
                        <th align="center">Poster</th>
                        <th align="left">Nguồn</th>
                        <th align="left">Hành động</th>
                      </tr>
                    </thead>
                    <tbody>
                      <c:forEach var="v" items="${videos}">
                        <tr>
                          <td>${v.videoId}</td>
                          <td><c:out value="${v.title}"/></td>
                          <td><c:out value="${v.category != null ? v.category.catename : 'N/A'}"/></td>
                          <td align="center">
                            <c:choose>
                              <c:when test="${not empty v.poster}">
                                <c:choose>
                                  <c:when test="${fn:startsWith(v.poster, '/')}">
                                    <img src="${pageContext.request.contextPath}${v.poster}" alt="poster" height="48"/>
                                  </c:when>
                                  <c:otherwise>
                                    <img src="${v.poster}" alt="poster" height="48"/>
                                  </c:otherwise>
                                </c:choose>
                              </c:when>
                              <c:otherwise>-</c:otherwise>
                            </c:choose>
                          </td>
                          <td>
                            <c:choose>
                              <c:when test="${not empty v.source}">
                                <c:choose>
                                  <c:when test="${fn:startsWith(v.source, '/')}">
                                    <a href="${pageContext.request.contextPath}${v.source}" target="_blank">Xem</a>
                                  </c:when>
                                  <c:otherwise>
                                    <a href="${v.source}" target="_blank">Xem</a>
                                  </c:otherwise>
                                </c:choose>
                              </c:when>
                              <c:otherwise>-</c:otherwise>
                            </c:choose>
                          </td>
                          <td>
                            <c:if test="${currentUser != null && v.owner != null && currentUser.userId == v.owner.userId}">
                              <a href="${pageContext.request.contextPath}/admin/video/edit?id=${v.videoId}">Cập nhật</a>
                              &nbsp;|&nbsp;
                              <a href="${pageContext.request.contextPath}/admin/video/delete?id=${v.videoId}" onclick="return confirm('Xóa video này?')">Xóa</a>
                            </c:if>
                          </td>
                        </tr>
                      </c:forEach>
                    </tbody>
                  </table>
                </td>
              </tr>
            </table>
          </td>

          <!-- Form -->
          <td width="34%">
            <table width="100%" cellpadding="10" cellspacing="0" border="1" bordercolor="#c8e6c9">
              <tr bgcolor="#e8f5e9"><td><b><c:if test="${empty video}">Thêm video</c:if><c:if test="${not empty video}">Cập nhật video</c:if></b></td></tr>
              <tr>
                <td>
                  <c:set var="isEdit" value="${not empty video}"/>
                  <form method="post" enctype="multipart/form-data" action="${pageContext.request.contextPath}<c:out value='${isEdit ? "/admin/video/update" : "/admin/video/create"}'/>">
                    <c:if test="${isEdit}">
                      <input type="hidden" name="id" value="${video.videoId}"/>
                    </c:if>
                    <table width="100%" cellpadding="6" cellspacing="0" border="0">
                      <tr><td>Tiêu đề</td></tr>
                      <tr><td><input type="text" name="title" value="<c:out value='${isEdit ? video.title : ""}'/>" required/></td></tr>

                      <tr><td>Mô tả</td></tr>
                      <tr><td><textarea name="description" rows="3" style="width:100%"><c:out value='${isEdit ? video.description : ""}'/></textarea></td></tr>

                      <tr><td>Danh mục</td></tr>
                      <tr><td>
                        <select name="cateId">
                          <option value="">-- Chọn danh mục --</option>
                          <c:forEach var="c" items="${categories}">
                            <option value="${c.cateid}" <c:if test='${isEdit && video.category != null && video.category.cateid == c.cateid}'>selected</c:if>>
                              <c:out value='${c.catename}'/>
                            </option>
                          </c:forEach>
                        </select>
                      </td></tr>

                      <tr><td>Poster (URL ảnh - tùy chọn)</td></tr>
                      <tr><td><input type="text" name="poster" value="<c:out value='${isEdit ? video.poster : ""}'/>"/></td></tr>

                      <tr><td>Hoặc tải ảnh (png, jpg, jpeg, gif, webp, svg)</td></tr>
                      <tr><td><input type="file" name="posterFile" accept="image/*"/></td></tr>

                      <tr><td>Nguồn video (URL mp4 - tùy chọn)</td></tr>
                      <tr><td><input type="text" name="source" value="<c:out value='${isEdit ? video.source : ""}'/>"/></td></tr>

                      <tr><td>Hoặc tải video (.mp4)</td></tr>
                      <tr><td><input type="file" name="sourceFile" accept="video/mp4"/></td></tr>

                      <tr>
                        <td align="center">
                          <table cellpadding="8" cellspacing="0" border="0">
                            <tr>
                              <td bgcolor="#2e7d32" align="center"><input type="submit" value="Submit"></td>
                              <c:if test="${isEdit}">
                                <td><a href="${pageContext.request.contextPath}/admin/video">Hủy</a></td>
                              </c:if>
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