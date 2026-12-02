
<!DOCTYPE html>
<%@page contentType="text/html" pageEncoding="windows-1251"%>
<html>
    <head>
   <jsp:useBean id="loginuser" class="Login.User" scope="application"/>
   <% if(loginuser.getAccessLevel()>1 || loginuser.getName()==null){%>
    <META http-equiv="refresh" content="0; URL=login.jsp">
   <%} %>
        <title>���������� �������������� ��������������</title>
        <meta http-equiv="Content-Type" content="text/html; charset=windows-1251">
    </head>
    <body>
         <h2>  <a href="admin.jsp">�����</a> </h2> 
         
        <div align="center">
        <p>Редактор спецификаций СПЦ перенесён в новый веб-портал: <a href="index.html">Открыть портал НПК-2</a>.</p>
	</div>
        
    </body>
</html>