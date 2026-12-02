/*
 * To change this template, choose Tools | Templates
 * and open the template in the editor.
 */
package servlets.Login.Servlets;

import java.io.IOException;
import javax.servlet.ServletContext;
import javax.servlet.ServletException;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import servlets.Dispatcher;
public class Registration extends Dispatcher {
    @Override
    public String getServletInfo(){
        return "Registration servlet";
    }
    @Override
    public void doPost(HttpServletRequest request, HttpServletResponse response)
    throws ServletException, IOException {
        ServletContext ctx = getServletContext();
        if (request.getParameter("login")!=null){
            this.forward("/CheckUser", request, response);
        } else if (request.getParameter("registration")!=null) {
            this.forward("/registration.jsp", request, response);
        }
    }
}
