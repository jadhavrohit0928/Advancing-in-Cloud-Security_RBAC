package com.fileData;

import java.io.File;
import java.io.IOException;
import java.sql.Connection;
import java.sql.PreparedStatement;

import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.*;

import com.connection.Dbconn;

@WebServlet("/deletefile")
public class deletefile extends HttpServlet {
	private static final long serialVersionUID = 1L;
    
    public deletefile() {
        super();
        // TODO Auto-generated constructor stub
    }

    protected void doGet(HttpServletRequest request, HttpServletResponse response)
			throws ServletException, IOException {

		String filename = request.getParameter("filenamedb");
		String user = (String) request.getSession().getAttribute("emailid");
		System.out.println("FileName= "+filename +"User= "+user);

		if (filename == null || user == null) {
			response.sendRedirect("error.jsp");
			return;
		}

		// Delete from database
		try {
			Connection con = Dbconn.conn();
			PreparedStatement ps = con.prepareStatement("DELETE FROM fileinfo WHERE filename=? AND user=?");
			ps.setString(1, filename);
			ps.setString(2, user);

			int rowsAffected = ps.executeUpdate();

			if (rowsAffected > 0) {
				// Delete physical file from server folder
				String uploadPath = getServletContext().getRealPath("/") + "upload" + File.separator + filename;
				File file = new File(uploadPath);
				if (file.exists()) {
					file.delete();
				}
			}

			response.sendRedirect("FileDownload.jsp?delete");

		} catch (Exception e) {
			e.printStackTrace();
			response.getWriter().println("Error occurred: " + e.getMessage());
		}
	}
}