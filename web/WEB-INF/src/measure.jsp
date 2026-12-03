<%@page import="Login.User"%>
<%@page import="java.util.Vector"%>
<%@page import="servlets.psijournal.GetMeasuredMSK"%>
<%@page import="java.util.Date"%>
<%@page import="java.text.SimpleDateFormat"%>
<%@page contentType="text/html" pageEncoding="UTF-8"%>
<!DOCTYPE html>
<head>
   <meta http-equiv="content-type" content="text/html; charset=utf-8" />
<title>База данных измерений НПК-2</title>
<meta name="keywords" content="" />
<meta name="description" content="" />
<link href="default.css" rel="stylesheet" type="text/css" />
<link href="style.css" rel="stylesheet" type="text/css" />
</head>
<body>
<div id="wrapper">
	<div id="header">
		<h1>НПК-2</h1>
                <%!
        	String getFormattedDate ()
 	{
 	 	SimpleDateFormat sdf = new SimpleDateFormat ("dd.MM.yyyy hh:mm:ss");
 	 	return sdf.format (new Date ());
 	}
              %>
              <%
              User loginuser = (User)session.getAttribute("loginuser");
              %>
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
	<div id="newmenu">
		<ul class="nav">
    <li><a href="index.jsp">Главная</a></li>
    <li><a  href="#">ПСИ</a>
        <ul class="subs">
            <li><a href="#">ПСИ Трансат</a></li>
            <li><a href="MeasurePsiSelect?Psi=2">Старение</a></li>
            <li><a href="#">Шумы</a></li>
            <li><a href="#">Паразиты</a></li>
            <li><a href="MeasurePsiSelect?Psi=5">Автоматическое ПСИ</a></li>
            <li><a href="MeasurePsiSelect?Psi=6">Журнал ПСИ</a></li>
            
        </ul>
    </li>
    <li><a  href="#">Поиск</a>
        <ul class="subs">
            <li><a href="search.jsp">Поиск МСК и номеров</a></li>
            <li><a href="#">Поиск данных</a></li>
            
        </ul>
    </li>
    <li><a  href="Search.jsp">Документы</a>
        <ul class="subs">
            <li><a href="psiChanges.jsp">Изменения</a></li>
            <li><a href="#">ТУ</a></li>
            <li><a href="#">Спецификации</a></li>
            <li><a href="#">Контрольные карты</a></li>
            <li><a href="#">Технологические карты</a></li>
            <li><a href="#">Инструкции</a></li>
        </ul>
    </li>
     <li><a  href="Search.jsp">База Данных</a>
        <ul class="subs">
            <li><a href="psiChanges.jsp">Изменения</a></li>
            <li><a href="MeasurePsiSelect?Psi=7">Температурные интервалы</a></li>
            <li><a href="#">Спецификации</a></li>
            <li><a href="MeasurePsiSelect?Psi=8">Файловый Архив</a></li>
            <li><a href="MeasurePsiSelect?Psi=9">Коррекция угла среза</a></li>
            <li><a href="#">Технологические карты</a></li>
            <li><a href="#">Инструкции</a></li>
        </ul>
    </li>
   
    <li><a href="index.jsp">Назад</a></li>
    
</ul>
	</div>
    
	<div id="content">
		<div id="colOne">
			<h2>База данных измерений НПК-2</h2>
                        <h2>Последние выполненые измерения</h2>
					 
         <%   
             GetMeasuredMSK msk = new GetMeasuredMSK();                                    
             Vector lsv = msk.get(10);
           out.println("<ul>");  
          for (int j=0; j<lsv.size(); j++){
          Vector temp =(Vector) lsv.get(j);
          if (temp.get(1)!=null & temp.get(2)!=null){
          out.println("<li> МСК "+temp.get(1).toString()+"   Спецификация "+temp.get(2).toString()+"</li>");
                   }               
                }
          out.println("</ul>");
                 
        %>   
                       
			
		</div>
	  <div id="colTwo">
              
			<h2>Информация</h2>
                        <h4>
                        <p> Для работы некотрых элементов сайта необходимо установить дополнительное <a href="software.jsp"><strong>программное обеспечение</strong></a><p>
                        
                        </h4>
		</div>
		<div style="clear: both;">&nbsp;</div>
	</div>
	<div id="footer">
		
	</div>
</div>
</body>
</html>
