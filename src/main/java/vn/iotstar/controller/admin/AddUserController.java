package vn.iotstar.controller.admin;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.MultipartConfig;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.Part;
import vn.iotstar.entity.User;
import vn.iotstar.service.UserService;
import vn.iotstar.service.Impl.UserServiceImpl;
import vn.iotstar.utils.UploadUtils;

import java.io.IOException;

@WebServlet(urlPatterns = "/admin/user/create")
@MultipartConfig
public class AddUserController extends HttpServlet {

    private transient UserService userService;

    @Override
    public void init() {
        userService = new UserServiceImpl();
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        req.setCharacterEncoding("UTF-8");
        String username = req.getParameter("username");
        String password = req.getParameter("password");
        String fullName = req.getParameter("fullName");
        String phone = req.getParameter("phone");
        String imageText = req.getParameter("image");
        String roleIdStr = req.getParameter("roleId");
        Integer roleId = 1;
        try { if (roleIdStr != null && !roleIdStr.isBlank()) roleId = Integer.valueOf(roleIdStr); } catch (NumberFormatException ignored) {}

        Part imagePart = null;
        try { imagePart = req.getPart("imageFile"); } catch (Exception ignored) {}
        String uploaded = null;
        if (imagePart != null && imagePart.getSize() > 0) {
            uploaded = UploadUtils.saveToUploads(req, imagePart);
        }
        String finalImage = (uploaded != null) ? uploaded : imageText;

        User u = new User();
        u.setUsername(username);
        u.setPassword(password);
        u.setFullName(fullName);
        u.setPhone(phone);
        u.setRoleId(roleId);
        u.setImage(finalImage);

        userService.create(u);
        resp.sendRedirect(req.getContextPath() + "/admin/user");
    }
}
