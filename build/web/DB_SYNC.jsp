<%@page import="java.util.ArrayList"%>
<%@page import="Admin.DB.Read.GetElementsArray"%>
<%@page import="java.util.HashMap"%>
<%@page import="Admin.Servers.Servers"%>
<!DOCTYPE html PUBLIC "-//W3C//DTD HTML 4.01 Transitional//EN"
"http://www.w3.org/TR/html4/loose.dtd">
<%@page contentType="text/html" pageEncoding="UTF-8"%>
<%@page import="java.util.Date"%>
<%@page import="java.text.SimpleDateFormat"%>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<head>
    <jsp:useBean id='loginuser' class='Login.User' scope="application"/>
    
   <% if(loginuser.getAccessLevel()>1 || loginuser.getName()==null){%>
    <META http-equiv="refresh" content="0; URL=login.jsp">
   <%} %>
<title>Синхронизация БД</title>
<meta http-equiv="Content-Type" content="text/html; charset=windows-1251">
<style type="text/css">

body {
margin : 0;
padding : 0;  
}
.header {
height:30px;margin : 0;padding : 0;  
}
.content{
padding : 0;
margin: 0;
}
.top_left{
background: url(im/b_hm.png) no-repeat;
height:66px;
padding : 0;
margin: 0;
}
.center_left{
background: url(im/b_bm.png) repeat-y;  
padding : 0;
margin: 0;
}
.foot_left{
background: url(im/b_fm.png) no-repeat;
height:90px;
padding : 0;
margin: 0;text-align:center;
font:11px verdana, arial, helvetica, sans-serif;
}
.copy_left{
padding : 0;
margin: 0;text-align:center;
font:10px verdana, arial, helvetica, sans-serif;
}

.left p{
padding : 0;
margin: 0 14px 0 28px;
font:11px verdana, arial, helvetica, sans-serif;
line-height:1.5;
}
.center p{
padding : 0 24px 0 26px;
margin: 0;line-height:1.5;
font-size: 11pt;
}
.top{
background: url(im/b_h.png) no-repeat;
height:69px;
padding : 0;
margin: 0;
}
.center{
background: url(im/b_b.png) repeat-y;  
padding : 0;
margin: 0;
}
.foot{
background: url(im/b_f.png) no-repeat;
height:43px;
padding : 0;
margin: 0;
}

.footer{
background: url(im/body_foot.png) no-repeat;
height:125px;
padding : 0;margin: 0;
text-align:center;font:11px verdana, arial, helvetica, sans-serif;
}
.menu li{
padding : 0 0 7px 0;
}

ul.menu {
 margin: 0 0 0 28px; 
 padding: 0; 
list-style-type: none;
line-height:1.1;
}

.menu li a {
color:#808080;
font:12px verdana, arial, helvetica, sans-serif;
text-decoration:none;font-weight:900;
}

.menu li a:visited {
color:#808080;
font:12px verdana, arial, helvetica, sans-serif;
font-weight:900;
}

.menu li a:hover,.menu li a:active {
color:#454545;
font:12px verdana, arial, helvetica, sans-serif;
font-weight:900;text-decoration:underline;
}


span { display:none;} 
em{
color:#D0BFB9;
font:26px verdana, arial, helvetica, sans-serif;
font-weight:700;
margin: 0;padding : 0;
}
h2 {
color:#666;
font:18px verdana, arial, helvetica, sans-serif;
font-weight:900;
margin: 28px 0 0 28px;padding : 0;
}
h3 {
color:#666;
font:18px verdana, arial, helvetica, sans-serif;
font-weight:900;
 margin: 28px 0 0 28px;padding : 0;
}
h4 {
color:#9B6D64;
font:16px verdana, arial, helvetica, sans-serif;
font-weight:900;
 margin: 18px 0 12px 28px;padding : 0;
}
h5 {
color:#666;
font:18px verdana, arial, helvetica, sans-serif;
font-weight:900;
 margin: 1px 0 8px 28px;padding : 0;
}
a.auto, a.auto:hover, a.auto:visited {
color : #808080;
text-decoration:none;
}

a.valid, a.valid:hover, a.valid:visited {
color : #808080;
text-decoration:none;
margin: 0 0 0 18px;
}

a {
text-decoration:none;
}

a img {
border:none;
}

.banner{
 margin: 0 18px 0 18px;padding : 0;
}

hr {background-color:#ccc;color:#ccc;height:1px;border-width:0px;width:90%;text-align:center;}

.ph{border-top:1px solid #ccc;border-left:1px solid #ccc;}

.ph0{border-left:1px solid #ccc;}

.photo1{float : right;padding : 0;
margin: 0 32px 0 4px;}
.photo{float : left;margin: 0 6px 0 12px;}


.ban{ 
width:90%;
margin:0 auto;
padding:0;
}

.search_left{ 
width:80%;
margin:0 auto;
padding:0;
}

.inputtext{
position:absolute;
left:19px; top:6px; 
border:0px; height:12px; 
width:117px; line-height:16px; 
font-size:10px; 
background: transparent;
padding:2px 0 0 5px; 
}
.button{
position:absolute; left:152px; top:4px;
}


</style>
</head>
<body>
   <style>
table {
      border-collapse: collapse;
      border: 2px solid rgb(200,200,200);
      letter-spacing: 1px;
      font-size: 0.8rem;
    }
td, th {
      border: 1px solid rgb(190,190,190);
      padding: 10px 20px;
    }
td {
      text-align: center;
    }
</style>
<tr>
<td class="header">
<table border="0" cellpadding="0" cellspacing="0" width="100%">
<tr>
<td width="400" align="left">
<h1>Синхронизация БД</h1>
</td>
<td width="720" align="center">
<h2> Добро пожаловать: <%=loginuser.getFName()%>   <%=loginuser.getName()%>  <%=loginuser.getPName()%></h2><br> 
</td>
</table>
</td>
</tr>
<tr>
<td>
<table border="0" cellpadding="0" cellspacing="0" width="100%" id="table2">
<tr>
<td width="500" valign="top">
<table border="0" cellpadding="0" cellspacing="0" width="100%" id="table3">
<tr>
<td width="100%" valign="top" class="top_left">
<h3>Команды</h3>
</td>
</tr>
<tr>
<td width="100%" valign="top" class="center_left">
<ul class="menu">
<li><a href="admin.jsp" title="Main">Главная</a></li>
<li><a href="Get_DB_Tables_Sync_Status" title="mySQL_Status">Статус синхронизации mySQL</a></li>
<li><a href="DB_Sync_Start" title="DB_Start">Запуск синхронизации mySQL</a></li>
<li><a href="DB_mySQL_SYNC_STOP" title="DB_Stop">Остановка синхронизации mySQL</a></li>
<li><a href="GET_MSSQL_DB_SYNC_STATUS" title="MSSQL_TEST">Проверка статуса синхронизации MSSQL</a></li>
<li><a href="SyncMSSQL" title="MSSQL_Start">Запуск синхронизации MSSQL</a></li>
<li><a href="SyncLotsData" title="MSSQL_Start1">Запуск синхронизации MSSQL Извещение</a></li>
<li><a href="SyncMSKRQ" title="MSSQL_Start2">Запуск синхронизации MSSQL МСК</a></li>
<li><a href="SyncNomenklatura" title="MSSQL_Start3">Запуск синхронизации MSSQL Номенклатура</a></li>
<li><a href="SyncRTypes" title="MSSQL_Start4">Запуск синхронизации MSSQL Типы резонаторов</a></li>
<li><a href="SuncLotsRK" title="MSSQL_Start5">Запуск синхронизации MSSQL Лоты</a></li>
<li><a href="Sync1CZakaz" title="Запуск синхронизации таблицы 1с Заказы">Запуск синхронизации MSSQL Заказы_1С_Новые</a></li>
<li><a href="DB_MSSQL_SYNC_STOP" title="MSSQL_DB_Stop">Остановка синхронизации MSSQL</a></li>

</ul>
</td>
</tr>

</table>
</td>
<td width="720" valign="top">
<table border="0" cellpadding="0" cellspacing="0" width="100%" id="table4">
<tr>
<td width="100%" valign="top" class="top">
 <h2>Сообщения</h2> 
</td>
</tr>
<tr>
 <td width="100%" valign="top" class="top">    
<h2>Лог синхронизации mySQL</h2> 
</tr>
<tr>
<table> 
    <tr>
        <th>Время</th>
        <th width="500" >Сообщение</th>
    </tr>   
<% Servers sr = new Servers();
HashMap Servers=sr.getMYSQLServers();
HashMap ControlServer=(HashMap)Servers.get("Control");
HashMap Control=(HashMap)ControlServer.get("Server");
GetElementsArray t= new GetElementsArray("mySql","db_sync_log",Control);
HashMap usl = new HashMap();
usl.put("Sort", "ID");
usl.put("SortWay", "DESC");
ArrayList log =t.GetArray(usl, null, 0, 10);
for (int i=0;i<log.size();i++){
    HashMap rec=(HashMap)log.get(i);%>
    <tr>
        <td><%=rec.get("time").toString()%> </td>
        <td><%=rec.get("log").toString()%> </td>
    </tr> 

<%}

%>

 </table>  
</tr>
<tr>
    <td></td>    
<td width="500" valign="top" class="top">    
<h2>Лог синхронизации MSSQL</h2> 
</td>
</tr>
<tr>
  <td></td>    
<td>
<table>
    <tr>
        <th>Время</th>
        <th width="500" >Сообщение</th>
    </tr>   
    <% 

GetElementsArray t1 = new GetElementsArray("mySql","db_mssql_sync_log",Control);
HashMap usl1 = new HashMap();
usl1.put("Sort", "ID");
usl1.put("SortWay", "DESC");
ArrayList logMS =t1.GetArray(usl1, null, 0, 10);
for (int i=0;i<logMS.size();i++){
    HashMap rec1=(HashMap)logMS.get(i);%>
    <tr>
        <td><%=rec1.get("time").toString()%> </td>
        <td><%=rec1.get("log").toString()%> </td>
    </tr> 

<%}

%>
 </td>   
    
</table>
    
</tr>


</table>

</body>
</html>