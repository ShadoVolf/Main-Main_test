/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package servlets.update.Sevlet.Ajax;

import java.io.IOException;
import java.io.InputStream;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.io.OutputStream;
import java.io.PrintWriter;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.Vector;
import javax.servlet.ServletException;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import servlets.update.Program_Update;

/**
 *
 * @author dima
 */
public class Update extends HttpServlet {

    /**
     * Processes requests for both HTTP <code>GET</code> and <code>POST</code>
     * methods.
     *
     * @param request servlet request
     * @param response servlet response
     * @throws ServletException if a servlet-specific error occurs
     * @throws IOException if an I/O error occurs
     */
    protected void processRequest(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        response.setContentType("text/html;charset=UTF-8");
        try {
			response.setContentType("application/x-java-serialized-object");	
			InputStream in = request.getInputStream();
			ObjectInputStream inputFromApplet = new ObjectInputStream(in);
			HashMap echo = (HashMap) inputFromApplet.readObject(); //Получаем входные данные
                        HashMap result = new HashMap();
                        String Command = echo.get("Command").toString();
                        String IP = echo.get("IP").toString();
                        String ID = echo.get("ID").toString();
                        Program_Update up = new Program_Update(IP, ID);
                        switch (Command) {
                            case "List": //Выдает список файлов для проверки 
                                ArrayList update_lis = (ArrayList) up.getUpdateList();
                                result.put("ID", ID);
                                result.put("List", update_lis);
                                break;
                            case "GetFiles":
                                ArrayList dataINF = (ArrayList)echo.get("INF");
                                ArrayList res = (ArrayList) up.getUpdatedFiles(dataINF);
                                result.put("ID", ID);
                                result.put("List", res);
                                break;
                        }
                        
                        OutputStream outstr = response.getOutputStream();
            try (ObjectOutputStream oos = new ObjectOutputStream(outstr)) {
                oos.writeObject(result);
                oos.flush();
            }
                       
		} catch (IOException e) {
			
		} catch (ClassNotFoundException e) {
        }
         finally {            
            
        }
    }

    // <editor-fold defaultstate="collapsed" desc="HttpServlet methods. Click on the + sign on the left to edit the code.">
    /**
     * Handles the HTTP <code>GET</code> method.
     *
     * @param request servlet request
     * @param response servlet response
     * @throws ServletException if a servlet-specific error occurs
     * @throws IOException if an I/O error occurs
     */
    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        processRequest(request, response);
    }

    /**
     * Handles the HTTP <code>POST</code> method.
     *
     * @param request servlet request
     * @param response servlet response
     * @throws ServletException if a servlet-specific error occurs
     * @throws IOException if an I/O error occurs
     */
    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        processRequest(request, response);
    }

    /**
     * Returns a short description of the servlet.
     *
     * @return a String containing servlet description
     */
    @Override
    public String getServletInfo() {
        return "Short description";
    }// </editor-fold>

}
