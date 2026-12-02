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
import javax.servlet.http.HttpSession;
import servlets.Dispatcher;
import Login.User;
import Login.UserClass;
 
public class CheckUser extends Dispatcher {
    @Override
    public String getServletInfo(){
        return "Registration servlet";
    }
   
    @Override
    public void service(HttpServletRequest request, HttpServletResponse response)
    throws ServletException, IOException {
        UserClass t = new UserClass();
        User user = t.findUser(request.getParameter("user"),request.getParameter("password"));
        ServletContext ctx = getServletContext();
        if (user == null){
            this.forward("/registration.jsp", request, response);
         }
        else {
            
                 ctx.setAttribute("loginuser", user);
                 HttpSession session = request.getSession();
                 session.setAttribute("loginuser", user); 
                 this.forward("/index.jsp", request, response);
                 
                }
         }
    
   
   }
