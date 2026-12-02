<%-- 
    Document   : psiChange
    Created on : 15.06.2012, 12:21:08
    Author     : User
--%>

<%@page import="servlets.ListChanges"%>
<%@page import="java.util.Vector"%>
<%@page contentType="text/html" pageEncoding="UTF-8"%>
<!DOCTYPE html>
<html>
    <head>
         <jsp:useBean id="loginuser" class="Login.User" scope="application"/>
   <% if(loginuser.getAccessLevel()>5 || loginuser.getName()==null){%>
    <META http-equiv="refresh" content="0; URL=login.jsp">
   <%} %>
        <meta http-equiv="Content-Type" content="text/html; charset=UTF-8">
        <title>Изменения в программах Измерений</title>
       
    </head>
    <body>
        <h2>  Изменения в программе Журнал Маркировки </h2>  
        <div align="Left">
            <ul
                <li> </li>
                
        <%
       ListChanges ttt = new ListChanges();
      Vector lines = ttt.list(4);
        for (int i=0; i<lines.size();i++){
              Vector temp=(Vector) lines.get(i);
              out.print("<li> Выполнено  "+temp.get(0).toString()+"  Дата изменения "+temp.get(1).toString()+"</li>");
            }
          %>
        </ul>
        </div>
      
        <h2>  Изменения в программе Измерения  </h2>  
        <div align="Left">
            <ul
                <li> </li>
                
        <%
       
      Vector lines1 = ttt.list(5);        
        for (int i=0; i<lines1.size();i++){
              Vector temp=(Vector) lines1.get(i);
              out.print("<li> Выполнено  "+temp.get(0).toString()+"  Дата изменения "+temp.get(1).toString()+"</li>");
            }
          %>
        </ul>
        </div>
      
        
         <h2>  Изменения в программе создание спецификаций (Допуск Администратор)  </h2>  
        <div align="Left">
            <ul
                <li> </li>
                
        <%Vector lines2 = ttt.list(6); 
        for (int i=0; i<lines2.size();i++){
              Vector temp=(Vector) lines2.get(i);
              out.print("<li> Выполнено  "+temp.get(0).toString()+"  Дата изменения "+temp.get(1).toString()+"</li>");
            }
          %>
        </ul>
        </div>
               <h2>  Изменения в программе ПОИСК  </h2>  
        <div align="Left">
            <ul
                <li> </li>
                
        <%Vector lines3 = ttt.list(7);
        for (int i=0; i<lines3.size();i++){
              Vector temp=(Vector) lines3.get(i);
              out.print("<li> Выполнено  "+temp.get(0).toString()+"  Дата изменения "+temp.get(1).toString()+"</li>");
            }
          %>
        </ul>
        </div> 
    </body>
</html>

