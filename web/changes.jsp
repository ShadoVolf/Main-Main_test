<%-- 
    Document   : Changes
    Created on : 15.06.2012, 12:21:08
    Author     : User
--%>

<%@page import="servlets.GetPrograms"%>
<%@page import="servlets.ListChanges"%>
<%@page import="java.util.Vector"%>
<%@page contentType="text/html" pageEncoding="UTF-8"%>
<!DOCTYPE html>
<html>
    <head>
            <meta http-equiv="Content-Type" content="text/html; charset=UTF-8">
        <title>Список изменений</title>
       
    </head>
    
    <body>
        <div align="Left">
         <h2>  <a href="index.jsp">Назад</a> </h2> 
        </div>
        <ul>
                            
				
          <%   
             GetPrograms h = new GetPrograms();                                    
            Vector progs = h.getType();
          for (int j=0; j<progs.size(); j++){
          Vector progstemp =(Vector) progs.get(j);
          
          out.println("<li> <h2>"+progstemp.get(1).toString()+"</h2> </li>");
          out.println("<ul>");
           ListChanges ttt2 = new ListChanges();
           int k=(Integer)progstemp.get(0);
             Vector lines = ttt2.list(k);      
         for (int i=0; i<lines.size();i++){
              Vector temp=(Vector) lines.get(i);
              out.print("<li> Выполнено  "+temp.get(0).toString()+"  Дата изменения "+temp.get(1).toString()+"</li>");
            }
          out.println("</ul>");
                 }
        %>
</ul>
    </body>
</html>


