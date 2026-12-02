/*
 * To change this template, choose Tools | Templates
 * and open the template in the editor.
 */
package servlets.Login.Servlets;

import servlets.Options.NPK2ServerConstants;
import java.io.IOException;
import javax.servlet.ServletContext;
import javax.servlet.ServletException;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import servlets.Dispatcher;
import Login.User;
import Login.UserClass;
public class AddUser extends Dispatcher {
    @Override
     public String getServletInfo(){
        return "Add user servlet";
    } 
    @Override
       public void doPost(HttpServletRequest request, HttpServletResponse response)
    throws ServletException, IOException {
           ServletContext ctx = getServletContext();
            request.setCharacterEncoding("Cp1251");
        if (request.getParameter("save")!=null){
               String user = request.getParameter("user");
               String password = request.getParameter("password");
               String email = request.getParameter("email");
               String phone = request.getParameter("phone");
               String name = request.getParameter("Nname");
               String Fname = request.getParameter("Fname");
               String Pname = request.getParameter("Pname");
               String complex = request.getParameter("complex");
               String otdel = request.getParameter("otdel");
               User newUser = new User();
               newUser.setUser(user);
               newUser.setPassword(password);
               newUser.setEmail(email);
               newUser.setPhone(phone);
               newUser.setName(name);
               newUser.setComplex(complex);
               newUser.setOtdel(otdel);
               newUser.setFName(Fname);
               newUser.setPName(Pname);
               newUser.setAccessLevel(Integer.parseInt(NPK2ServerConstants.USER_DEFAULT_ACCESS_LEVEL));
               ctx.setAttribute("user", newUser);
               UserClass t = new UserClass();
               boolean res = t.saveUser(newUser);
               if (res) {
            this.forward("/successRegistration.jsp", request, response);
        } else {
            this.forward("/errorRegistration.jsp", request, response);
        }
        } else if (request.getParameter("cancel")!=null){
               this.forward("/index.jsp", request, response);
    }
}

}
