<%-- 
    Document   : markerChange
    Created on : 15.06.2012, 12:21:08
    Author     : User
--%>

<%@page import="servlets.ListChanges"%>
<%@page import="java.util.Vector"%>
<%@page contentType="text/html" pageEncoding="UTF-8"%>
<!DOCTYPE html>
<html>
    <head>

        <meta http-equiv="Content-Type" content="text/html; charset=UTF-8">
        <title>Изменения в программе Журнал Маркировки</title>
        <%!
        ListChanges ttt = new ListChanges();
      Vector lines = ttt.list(4);
      %>
    </head>
    <body>
        <h2>  Изменения в программе Журнал Маркировки </h2>  
        <div align="Left">
            <ul>
                <li> </li>
                
        <% for (int i=0; i<lines.size();i++){
              Vector temp=(Vector) lines.get(i);
              out.print("<li> Выполнено  "+temp.get(0).toString()+"  Дата изменения "+temp.get(1).toString()+"</li>");
            }
          %>
        </ul>
        </div>
    </body>
</html>
