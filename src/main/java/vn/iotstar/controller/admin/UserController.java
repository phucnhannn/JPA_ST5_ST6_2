package vn.iotstar.controller.admin;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.MultipartConfig;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import jakarta.servlet.http.Part;
import vn.iotstar.entity.User;
import vn.iotstar.service.UserService;
import vn.iotstar.service.Impl.UserServiceImpl;
import vn.iotstar.utils.UploadUtils;

import java.io.IOException;
import java.util.List;
import java.util.Optional;

@WebServlet(urlPatterns = {
        "/admin/user",
        "/admin/user/edit",
        "/admin/user/update",
        "/admin/user/delete"
})
@MultipartConfig
public class UserController extends HttpServlet {

    private transient UserService userService;

    @Override
    public void init() {
        userService = new UserServiceImpl();
    }

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        String path = req.getServletPath();
        switch (path) {
            case "/admin/user" -> showList(req, resp);
            case "/admin/user/edit" -> showEdit(req, resp);
            case "/admin/user/delete" -> delete(req, resp);
            default -> resp.sendError(HttpServletResponse.SC_NOT_FOUND);
        }
    }

    private void showList(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        String q = req.getParameter("q");
        List<User> items = (q == null || q.isBlank()) ? userService.findAll() : userService.search(q);
        HttpSession session = req.getSession(false);
        User current = (session != null) ? (User) session.getAttribute("currentUser") : null;
        req.setAttribute("currentUser", current);
        req.setAttribute("users", items);
        req.getRequestDispatcher("/views/admin/users.jsp").forward(req, resp);
    }

    private void showEdit(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        String idStr = req.getParameter("id");
        if (idStr != null) {
            try {
                Integer id = Integer.valueOf(idStr);
                Optional<User> u = userService.findById(id);
                u.ifPresent(user -> req.setAttribute("userItem", user));
            } catch (NumberFormatException ignored) { }
        }
        showList(req, resp);
    }

    private void delete(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        String idStr = req.getParameter("id");
        if (idStr != null) {
            try {
                Integer id = Integer.valueOf(idStr);
                HttpSession session = req.getSession(false);
                User current = (session != null) ? (User) session.getAttribute("currentUser") : null;
                // Tránh xóa chính mình
                if (current == null || !id.equals(current.getUserId())) {
                    userService.delete(id);
                }
            } catch (NumberFormatException ignored) { }
        }
        resp.sendRedirect(req.getContextPath() + "/admin/user");
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws IOException, ServletException {
        if ("/admin/user/update".equals(req.getServletPath())) {
            update(req, resp);
            return;
        }
        resp.sendError(HttpServletResponse.SC_METHOD_NOT_ALLOWED);
    }

    private void update(HttpServletRequest req, HttpServletResponse resp) throws IOException, ServletException {
        req.setCharacterEncoding("UTF-8");
        Integer id = Integer.valueOf(req.getParameter("id"));
        String username = req.getParameter("username");
        String password = req.getParameter("password");
        String fullName = req.getParameter("fullName");
        String phone = req.getParameter("phone");
        String imageText = req.getParameter("image");
        String roleIdStr = req.getParameter("roleId");
        Integer roleId = null;
        if (roleIdStr != null && !roleIdStr.isBlank()) {
            try { roleId = Integer.valueOf(roleIdStr); } catch (NumberFormatException ignored) {}
        }

        Part imagePart = null;
        try { imagePart = req.getPart("imageFile"); } catch (Exception ignored) {}
        String uploaded = null;
        if (imagePart != null && imagePart.getSize() > 0) {
            uploaded = UploadUtils.saveToUploads(req, imagePart);
        }

        Optional<User> uOpt = userService.findById(id);
        if (uOpt.isPresent()) {
            User u = uOpt.get();
            if (username != null && !username.isBlank()) u.setUsername(username);
            if (password != null && !password.isBlank()) u.setPassword(password);
            u.setFullName(fullName);
            u.setPhone(phone);
            if (roleId != null) u.setRoleId(roleId);
            if (uploaded != null) u.setImage(uploaded);
            else if (imageText != null && !imageText.isBlank()) u.setImage(imageText);
            userService.update(u);
        }
        resp.sendRedirect(req.getContextPath() + "/admin/user");
    }
}
