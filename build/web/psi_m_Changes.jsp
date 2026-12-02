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
        <link href="default.css" rel="stylesheet" type="text/css" />
        <title>Изменения в программах Измерений</title>
       
    </head>
    <body>
    
      
        <h2>  Изменения в программе Измерения  </h2>  
        <div align="Left">
            <ul
                <li> </li>
                
        <%
       ListChanges ttt = new ListChanges();
      Vector lines1 = ttt.list(5);        
        for (int i=0; i<lines1.size();i++){
              Vector temp=(Vector) lines1.get(i);
              out.print("<li> Выполнено  "+temp.get(0).toString()+"  Дата изменения "+temp.get(1).toString()+"</li>");
            }
          %>
        </ul>
        </div>
 
    </body>
</html>

