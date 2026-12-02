

<%@page import="Login.User"%>
<%@page import="servlets.GetPoRazdel"%>
<%@page import="servlets.GetPrograms"%>
<%@page import="servlets.ListChanges"%>
<%@page import="java.util.Vector"%>
<%@page import="java.util.Date"%>
<%@page import="java.text.SimpleDateFormat"%>
<%@page contentType="text/html" pageEncoding="UTF-8"%>
<!DOCTYPE html>
<head>
<meta http-equiv="content-type" content="text/html; charset=utf-8" />
<title>Информационный портал НПК-2</title>
<meta name="keywords" content="" />
 <%
              User loginuser = (User)session.getAttribute("loginuser");
              %>

   <% if(loginuser!=null){
   if(loginuser.getAccessLevel()>10 || loginuser.getName()==null){%>
    <META http-equiv="refresh" content="0; URL=login.jsp">
   <%}}
                else {
                loginuser=new User();  
                loginuser.setFName("");
                loginuser.setPName("");
                loginuser.setName(""); 
              %>
      <META http-equiv="refresh" content="0; URL=login.jsp">        
            <% }%>
<meta name="description" content="" />
<link href="default.css" rel="stylesheet" type="text/css" />
<link href="style.css" rel="stylesheet" type="text/css" />
<link rel="stylesheet" href="vert_menu.css" type="text/css" />
</head>
<body>
<div id="wrapper">
	<div id="header">
		<h1>НПК-2 </h1>
                <%!
        	String getFormattedDate ()
 	{
 	 	SimpleDateFormat sdf = new SimpleDateFormat ("dd.MM.yyyy hh:mm:ss");
 	 	return sdf.format (new Date ());
 	}
              %>
              
   <div  align="center">
                <h2> Добро пожаловать: <%=loginuser.getFName()%>   <%=loginuser.getName()%>  <%=loginuser.getPName()%></h2><br>
                <h3>  
                <div id="time"></div>
<script language="JavaScript">
   <!--
   var pos = document.getElementById("time");
   function time() {
      var today = new Date();
      var day_of_week = ["Воскресенье", "Понедельник", "Вторник", "Среда", "Четверг", "Пятница", "Суббота"];
      var month_of_year = ["Января", "Февраля", "Марта", "Апреля","Май","Июня", "Июля", "Августа", "Сентября", "Октября", "Ноября", "Декабря"];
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
                
                
                
                </h3>
   </div>             
	</div>
	<div id="newmenu" >
<ul class="nav">
    <li><a  href="#">База Данных</a>
        <ul class="subs">
            <li><a href="nomenklatura.jsp">Номенклатура</a></li>
            <li><a href="registration.jsp">МСК</a></li>
            <li><a href="registration.jsp">ТУ</a></li>
            <li><a href="MeasureSelect?Select=2">База данных запчастей</a></li>
            <li><a href="#">Журнал ТО</a></li>
            
        </ul>
    </li>
          <li><a  href="#">Управление</a>
        <ul class="subs">
            <li><a href="admin.jsp">Администрирование</a></li>
            <li><a href="registration.jsp">Регистрация</a></li>
            
        </ul>
    </li>
    <li><a  href="#">Поиск</a>
        <ul class="subs">
            <li><a href="search.jsp">Поиск МСК и номеров</a></li>
            <li><a href="#">Поиск данных</a></li>
            
        </ul>
    </li>
    <li><a  href="#">Документы</a>
        <ul class="subs">
            <li><a href="documents.jsp">Документы</a></li>
            <li><a href="changes.jsp">Изменения</a></li>
            <li><a href="tu.jsp">ТУ</a></li>
            <li><a href="#">Спецификации</a></li>
            <li><a href="#">Контрольные карты</a></li>
            <li><a href="#">Технологические карты</a></li>
            <li><a href="#">Инструкции</a></li>
        </ul>
    </li>
     <li><a  href="#">Операции</a>
        <ul class="subs">
            <li><a href="MeasureSelect?Select=1">ПСИ</a></li>
            <li><a href="marker.jsp">Маркировка</a></li>
                   </ul>
    </li>
    <li><a  href="software.jsp">П.О.</a>
        <ul class="subs">
        <%   
            GetPoRazdel h1 = new GetPoRazdel();                                    
            Vector progsrr = h1.getRazdel();
          for (int j=0; j<progsrr.size(); j++){
          Vector progstemp =(Vector) progsrr.get(j);
          String ref="SoftSelect?Razdel0="+progstemp.get(0).toString();
           out.println("<li> <a href="+ref+">"+progstemp.get(1).toString()+"</a> </li>");
          
            }
        %>
            
            
                   </ul>
    </li>
    
    
</ul>
	</div>
	<div id="content">
		<div id="colOne">
			<h2>Добро пожаловать на информационный портал НПК-2</h2>
                        <h4>
			<p>Для просмотра ТУ,КД,технологической и любой другой документации перейдите в раздел <a href="#"><strong>Документы</strong></a> </p>
			<p>Для поиска данных на резонаторы и фильтры перейдите в раздел <a href="search.jsp"><strong>Поиск</strong></a> </p>
                        <p>Доступ в раздел <a href="admin.jsp"><strong>Управления</strong></a> и <a href="measure.jsp"><strong>Измерения</strong></a>  возможен только при наличии соответсвуещего допуска</p>
                         <p>Список последних изменений приведен ниже, информацию по измеряемым МСК можно посмотреть на странице <a href="measure.jsp"><strong>Измерения</strong></a> </p>
                         </h4>

			<ul>
                            
	<h4>			
          <%   
             GetPrograms h = new GetPrograms();                                    
            Vector progs = h.getType();
          for (int j=0; j<progs.size(); j++){
          Vector progstemp =(Vector) progs.get(j);
          
          out.println("<li> <h3>"+progstemp.get(1).toString()+"</h3> </li>");
          out.println("<ul>");
           ListChanges ttt2 = new ListChanges();
           int k=(Integer)progstemp.get(0);
             Vector lines = ttt2.list(k);      
             if (lines.size()>0){
              Vector temp=(Vector) lines.get(lines.size()-1);
              out.print("<li> Выполнено  "+temp.get(0).toString()+"  Дата изменения "+temp.get(1).toString()+"</li>");
                }
          out.println("</ul>");
                 }
        %>
			</ul>
	 </h4>		
		</div>
                        <div id="colTwo" align="left">
			<h2>Информация</h2>
                        <h4>
			<p>Для работы некотрых элементов сайта необходимо установить дополнительное <a href="software.jsp"><strong>программное обеспечение</strong></a><p>
			</h4>
                        </br></br>
                        <ul id="vert_menu" align="left">
                                  <li><a href=http://10.0.7.14/om-webmail?user=<%=loginuser.getMorionEmail()%>&pass=<%=loginuser.getEmailPass()%>><span>Сообщения</span></a></li>
                                 <li><a href="GetAddressBook"><span>Список адресов</span></a></li>
                                <li><a href="showEmailPassword"><span>Пароль к почте</span></a></li>
                                <li><a style="color: white" href="changes.jsp"><span>Все изменения</span></a></li>
                        </ul>
                        
                   
		</div>
		<div style="clear: both;">&nbsp;</div>
	</div>
	<div id="footer p">
            <h3>                       ОАО МОРИОН НПК-2 2014г.      </h3> 
		
	</div>
</div>
</body>
</html>
