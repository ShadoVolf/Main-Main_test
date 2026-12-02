<!DOCTYPE html PUBLIC "-//W3C//DTD HTML 4.01 Transitional//EN"
"http://www.w3.org/TR/html4/loose.dtd">
<%@page contentType="text/html" pageEncoding="UTF-8"%>
<%@page import="java.util.Date"%>
<%@page import="java.text.SimpleDateFormat"%>
<head>
    <jsp:useBean id="loginuser" class="Login.User" scope="application"/>
   <% if(loginuser.getAccessLevel()>1 || loginuser.getName()==null){%>
    <META http-equiv="refresh" content="0; URL=login.jsp">
   <%} %>
<title>Администрирование</title>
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
<table border="0" cellpadding="0" cellspacing="0" width="976" align="center">
<tr>
<td class="header">
<table border="0" cellpadding="0" cellspacing="0" width="100%">
<tr>
<td width="256" align="center">
<h1>Администрирование</h1>
</td>
<td width="720" align="center">

</td>
</table>
</td>
</tr>
<tr>
<td>
<table border="0" cellpadding="0" cellspacing="0" width="100%" id="table2">
<tr>
<td width="256" valign="top">
<table border="0" cellpadding="0" cellspacing="0" width="100%" id="table3">
<tr>
<td width="100%" valign="top" class="top_left">
<h3>Система управления порталом</h3>
</td>
</tr>
<tr>
<td width="100%" valign="top" class="center_left">
<ul class="menu">
<li><a href="index.jsp" title="Main">Главная</a></li>
<li><a href="DB_SYNC.jsp" title="Sync">Синхронизация БД</a></li>
<li><a href="spc.jsp" title="Specification">Спецификации</a></li>
<li><a href="URL" title="Volvo">Маркировка</a></li>
<li><a href="URL" title="Peugeot">Пользователи</a></li>
<li><a href="URL" title="Nissan">Программное обеспечение</a></li>
<li><a href="URL" title="Volkswagen">Документы</a></li>
<li><a href="URL" title="Citroen">Поиск</a></li>
<li><a href="URL" title="Subaru">Измерения</a></li>
<li><a href="URL" title="Opel">Сервера</a></li>
<li><a href="URL" title="Toyota">Библиотека</a></li>
<li><a href="URL" title="Renault">ТУ</a></li>
<li><a href="URL" title="Mitsubishi">Госты</a></li>
<li><a href="URL" title="Mazda">Инструкции</a></li>
<li><a href="URL" title="Mazda">Сообщения</a></li>
</ul>
<h3></h3>
</td>
</tr>
<tr>
<td width="100%" class="foot_left">
</td>
</tr>
<tr>

</tr>
<tr>
<td width="100%" align="center">
</td>
</tr>
<tr>
<td width="100%" align="center" class="copy_left" valign="bottom">
</td>
</tr>
</table>
</td>
<td width="720" valign="top">
<table border="0" cellpadding="0" cellspacing="0" width="100%" id="table4">
<tr>
<td width="100%" valign="top" class="top">
<h2> Добро пожаловать: <%=loginuser.getFName()%>   <%=loginuser.getName()%>  <%=loginuser.getPName()%></h2><br>    
<h2>Сообщения</h2>
</td>
</tr>
</table>
<div align="center">
 <%!
        	String getFormattedDate ()
 	{
 	 	SimpleDateFormat sdf = new SimpleDateFormat ("dd.MM.yyyy hh:mm:ss");
 	 	return sdf.format (new Date ());
 	}
              %>
              
		<h2>  
                    
                    
                    <div id="time"></div>
<script language="JavaScript">
   <!--
   var pos = document.getElementById("time");
   function time() {
      var today = new Date();
      var day_of_week = ["Воскресенье", "Понедельник", "Вторник", "Среда", "Четверг", "Пятница", "Суббота"];
      var month_of_year = ["Января", "Февраля", "Марта", "Апреля", "Июня", "Июля", "Августа", "Сентября", "Октября", "Ноября", "Декабря"];
      var day_ = day_of_week[today.getDay()];
      var date_ = today.getDate();
      var month_ = month_of_year[today.getMonth()];
      var year_ = today.getFullYear();
      var hours_ = today.getHours();
      var min_ = today.getMinutes();
      var sec_ = today.getSeconds();
      var zerom = zeros = '';
      if(min_ < 10) zerom = '0';
      if(sec_ < 10) zeros = '0';
      pos.innerHTML = day_+' '+date_+' '+month_+' '+year_+' г. '+hours_+':'+zerom+min_+':'+zeros+sec_;
   }
   setInterval(time, 1);
   //-->
</script>
                
                </h2>
</div>>    
</body>
</html>