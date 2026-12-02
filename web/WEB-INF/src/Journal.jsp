<%-- 
    Document   : Journal
    Created on : 03.12.2012, 11:43:33
    Author     : User
--%>
<%@page import="servlets.psijournal.psiData"%>
<%@page import="java.util.HashMap"%>
<%@page import="Login.User"%>
<%@page import="Login.UserClass"%>
<%@page import="servlets.nomenklatura.Nomenklatura_Res"%>
<%@page import="servlets.psijournal.GetPsiMachine"%>
<%@page import="servlets.psijournal.GetBrakParameters"%>
<%@page import="servlets.psijournal.GetMSKRQ"%>
<%@page import="servlets.psijournal.GetPsiJournal"%>
<%@page import="servlets.psijournal.GetPsiDate"%>
<?xml version="1.0" encoding="WINDOWS-1251" standalone="yes"?>
<%@page import="servlets.GetSpcRq"%>
<%@page import="java.util.Vector"%>
<%@page contentType="text/html;charset=Windows-1251"%>
<%@page import="java.util.Date"%>
<%@page import="java.text.SimpleDateFormat"%>
<!DOCTYPE html>
<html>
    <head>
        
        
        <jsp:useBean id="psijournal" class="servlets.psijournal.PsiJournalBean" scope="application"/>
        
         <link href="default1.css" rel="stylesheet" type="text/css" />
        
        
        <link href="layout1.css" rel="stylesheet" type="text/css" />
        
        <link href="menu_long.css" rel="stylesheet" type="text/css" />
        <meta http-equiv="Content-Type" content="text/html; charset=Windows-1251">
                  <script language="JavaScript" type="text/javascript">
/*<![CDATA[*/
var request;
var lrequest;
function createRequest()
{
try {
    request = new XMLHttpRequest();
  } catch (trymicrosoft) {
    try {
      request = new ActiveXObject("Msxml2.XMLHTTP");
    } catch (othermicrosoft) {
      try {
        request = new ActiveXObject("Microsoft.XMLHTTP");
      } catch (failed) {
        request = false;
      }
    }
  }

  if (!request)
    alert("Error initializing XMLHttpRequest!");
}
function clearSelect(oListbox)
{
  for (var i=oListbox.options.length-1; i >= 0; i--)
  {
      oListbox.remove(i);
  }
}

function addOption (oListbox, text, value, isDefaultSelected, isSelected)
{
  var oOption = document.createElement("option");
  oOption.appendChild(document.createTextNode(text));
  oOption.setAttribute("value", value);

  if (isDefaultSelected) oOption.defaultSelected = true;
  else if (isSelected) oOption.selected = true;

  oListbox.appendChild(oOption);
}

function getType() {
  createRequest();
  var Type = document.getElementById("Type").value;
  var url ="GetSpcRQ?Type=" + escape(Type);
  request.open("GET", url, true);
  request.onreadystatechange = setSpc;
  request.send(null);
  }
 function GetBarCode() {
  createRequest();
  var BarCode = document.getElementById("BarCodeInput").value;
  if (BarCode!=""){
  var url ="GetBarCode?Value=" + escape(BarCode);
  request.open("GET", url, true);
  request.onreadystatechange = setMSK_Plus;
  request.send(null);
 }
  } 
   function GetMSKIDByName() {
  createRequest();
  var MSKInput = document.getElementById("BarCodeInputMSK").value;
  if (MSKInput!=""){
  var url ="GetBarCodeMSK?Value=" + escape(MSKInput);
  request.open("GET", url, true);
  request.onreadystatechange = setMSK_Plus;
  request.send(null);
 }
  }
function getTypePlus() {
  createRequest();
  var Type = document.getElementById("TypePlus").value;
  var url ="GetSpcRQ?Type=" + escape(Type);
  request.open("GET", url, true);
  request.onreadystatechange = setSpcPlus;
  request.send(null);
  }  
function getYear() {
  createRequest();
  var Year = document.getElementById("Year").value;
  var url ="GetDatePsiServlet?Year=" + escape(Year)+"& Mounth=0";
  request.open("GET", url, true);
  request.onreadystatechange = setMounth;
  request.send(null);
  }
  function getMounth() {
  createRequest();
  var Mounth = document.getElementById("Mounth").value;
  var Year = document.getElementById("Year").value;
  var url ="GetDatePsiServlet?Year=" + escape(Year)+"&Mounth="+escape(Mounth);
  request.open("GET", url, true);
  request.onreadystatechange = setDate;
  request.send(null);
  }
   function getSpcPlus() {
  createRequest();
  var SpcPlus= document.getElementById("SpcPlus").value;
    var url ="GetMskReal?Spc=" + escape(SpcPlus);
  request.open("GET", url, true);
  request.onreadystatechange = setMSK;
  request.send(null);
  }
    function getMskPlus() {
  createRequest();
  var SpcPlus1= document.getElementById("SpcPlus").value;
    var url ="GetBrakTypeServlet?Spc=" + escape(SpcPlus1);
    for (var i=1;i<15;i++){
      var elIDN1="N"+i;
      var elIDCount1="Count"+i;
      document.getElementById(elIDN1).style.display="none";
      document.getElementById(elIDCount1).style.display="none";
    }
  request.open("GET", url, true);
  request.onreadystatechange = setBrak;
  request.send(null);
  }
    
  function setDate()
 {
     
  if (request.readyState == 4){
      	  var response = request.responseText.split("|");
          var objSel = document.getElementById("Date");
          clearSelect(objSel);
          addOption(objSel,"Все",0);
          for(var i=0; i<response.length;i++){
           addOption(objSel,response[i],response[i]);   
          }
 
  }
 } 
  function setMounth()
 {
     
  if (request.readyState == 4){
      	  var response = request.responseText.split("|");
          var objSel = document.getElementById("Mounth");
          clearSelect(objSel);
          addOption(objSel,"Все",0);
          for(var i=0; i<response.length;i++){
           addOption(objSel,response[i],response[i]);   
          }
 
  }
 } 
 function setSpc()
 {
     
  if (request.readyState == 4){
      	  var response = request.responseText.split("|");
          var objSel = document.getElementById("Spc");
          clearSelect(objSel);
          addOption(objSel,"Все",0);
          for(var i=0; i<response.length/2;i++){
           addOption(objSel,response[2*i+1],response[2*i]);   
          }
 
  }
 }
  function setSpcPlus()
 {
     
  if (request.readyState == 4){
      	  var response = request.responseText.split("|");
          var objSel = document.getElementById("SpcPlus");
          clearSelect(objSel);
          for(var i=0; i<response.length/2;i++){
           addOption(objSel,response[2*i+1],response[2*i]);   
          }
 
  }
 }
   function setMSK()
 {
     
  if (request.readyState == 4){
      	  var response = request.responseText.split("|");
          var objSel = document.getElementById("MSKPlus");
          clearSelect(objSel);
          for(var i=0; i<response.length/2;i++){
           addOption(objSel,response[2*i+1],response[2*i]);   
          }
 
  }
 }
    function setMSK_Plus()
 {
     
  if (request.readyState == 4){
      	  var response = request.responseText.split("|");
          if (response.length==6){
          document.getElementById("MSKBarCodeText").value=response[1];
          document.getElementById("SpcBarCodeText").value=response[3];
          document.getElementById("TypeBarCodeText").value=response[5];
          document.getElementById("MSKBarCodeValue").value=response[0];
          document.getElementById("SpcBarCodeValue").value=response[2];
          document.getElementById("TypeBarCodeValue").value=response[4];
          document.getElementById("BarCodeInput").value="";
          document.getElementById("BarCodeInputMSK").value="";
         createRequest();
  
    var url ="GetBrakTypeServlet?Spc=" + escape(response[2]);
    for (var i=1;i<15;i++){
      var elIDN1="N"+i;
      var elIDCount1="Count"+i;
      document.getElementById(elIDN1).style.display="none";
      document.getElementById(elIDCount1).style.display="none";
    }
  request.open("GET", url, true);
  request.onreadystatechange = setBrak;
  request.send(null);
       }        
 
  }
 }
 
    function setBrak()
 {
     
  if (request.readyState == 4){
      document.getElementById("count").style.display="";
      	  var response = request.responseText.split("|");
          for (var j=1;j<15;j++){
          var elIDN="N"+j;   
           var objSel = document.getElementById(elIDN);
          clearSelect(objSel);
          for(var i=0; i<response.length/2;i++){
           addOption(objSel,response[2*i+1],response[2*i]);   
          }
        }
        for (var k=2;k<15;k++){
            var t="N"+k;
            var t1="Count"+k;
            document.getElementById(t).style.display='none';
        document.getElementById(t1).style.display='none';
        }
        document.getElementById("N1").style.display='';
        document.getElementById("Count1").style.display='';  

  }
 }
 
 function create( name, attributes ) {
  var el = document.createElement( name );
  if ( typeof attributes == 'object' ) {
    for ( var i in attributes ) {
      el.setAttribute( i, attributes[i] );

      if ( i.toLowerCase() == 'class' ) {
        el.className = attributes[i];  // for IE compatibility

      } else if ( i.toLowerCase() == 'style' ) {
        el.style.cssText = attributes[i]; // for IE compatibility
      }
    }
  }
  for ( var i = 2; i<arguments.length; i++ ) {
    var val = arguments[i];
    if ( typeof val == 'string' ) { val = document.createTextNode( val ) };
    el.appendChild( val );
  }
  return el;
}
 function addRecord(){
   document.getElementById("addNew").style.display=""; 
   document.getElementById("BarCode").style.display="none";
   document.getElementById("DataType").value="Normal";
     
     
 }
  function hide(){
   document.getElementById("addNew").style.display="none";  
    document.getElementById("BarCode").style.display="none";
    document.getElementById("filtr").style.display="none";
    document.getElementById("count").style.display="none";
    
     
 }
 function addCode(){
   document.getElementById("BarCode").style.display="";  
   document.getElementById("addNew").style.display="none";  
   document.getElementById("count").style.display="none";
   document.getElementById("DataType").value="BarCode";
 }
 function addFiltr(){
   document.getElementById("filtr").style.display="";  
    document.getElementById("addNew").style.display="none"; 
    document.getElementById("BarCode").style.display="none";
    
    document.getElementById("count").style.display="none";
 }
 
 function addCountB(){
     for (var i=1; i<15;i++){
         var elIDN1="N"+i;
         var elIDCount1="Count"+i;
         var vf=document.getElementById(elIDCount1).value;
         if (vf>0){
             elIDN1="N"+(i+1);
             elIDCount1="Count"+(i+1);
          document.getElementById(elIDN1).style.display="";  
          document.getElementById(elIDCount1).style.display="";
         }
     }
     var vf=document.getElementById(elementId)
   document.getElementById("filtr").style.display="";  
     
     
 }
  
window.onload = function () {
    document.getElementById("addNew").style.display="none";
    document.getElementById("count").style.display="none";
    document.getElementById("BarCode").style.display="none";
    document.getElementById("filtr").style.display="none";
    
            };
 
 
</script>
        <title>Журнал ПСИ</title>
        
    </head>
    <body link="EE5C42" vlink="#912CEE" alink="#FFE1FF">
        <div align="center" >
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
        </div>
     <br>       

     
 <div id="newmenu" align="center">
		 <ul id="nav">
    <li><a href="index.jsp">Главная</a></li>
    <li><a href="MeasurePsiSelect?Psi=5">Автоматическое ПСИ</a></li>
    <li><a href="#">ПСИ Трансат</a></li>
    <li><a href="MeasurePsiSelect?Psi=2">Старение</a></li>
    <li><a href="#">Шумы</a></li>
    <li><a href="#">Паразиты</a></li>
    <li><a href="#">Изменения</a></li>
    <li><a href="MeasureSelect?Select=1">Назад</a></li>
    <div id="lavalamp"></div>
</ul>
	</div>   
     <div id="ss" name="ss" align="center">
         <form name="filtr" action="PsiJournalFiltr" method="POST" id="filtr" style="display:none">
             Оператор           
             <select name="Operator" >
                  <% 
        if(loginuser.getAccessLevel()<3){          
          UserClass temp = new UserClass();
          
         Vector userNames = temp.listAllUsers();
         out.print("<option value=0>Все</option>");
          for (int i=0; i<userNames.size();i++){
              Vector temp1=(Vector) userNames.get(i);
              out.print("<option value="+temp1.get(1).toString()+">"+temp1.get(0).toString()+"</option>");
            }
                 }
               else {
                out.print("<option value="+loginuser.getUserID()+">"+loginuser.getUser()+"</option>");
               }
          %>
                     
             </select>
            
            Дата  
             <select name="Date" id="Date">
                 <option value=0> Все</option>
                   <%
/*                   
          GetPsiDate tempdate = new GetPsiDate();
         Vector date = tempdate.getDate("0","0");
         out.print("<option value=0>Все</option>");
          for (int i=0; i<date.size();i++){
                out.print("<option value="+date.get(i).toString()+">"+date.get(i).toString()+"</option>");
            }
 * */
          %>   
             </select>
               
            Месяц
             <select name="Mounth" id="Mounth" onclick="getMounth();">
                 <option value=0> Все</option>
                      <% /*
          GetPsiDate tempmounth = new GetPsiDate();
         Vector mounth = tempmounth.getMounth("0");
         out.print("<option value=0>Все</option>");
          for (int i=0; i<mounth.size();i++){
                out.print("<option value="+mounth.get(i).toString()+">"+mounth.get(i).toString()+"</option>");
            }*/
          %> 
             </select>
            Год
             <select name="Year" id="Year" onchange="getYear();">
                            <% 
          GetPsiDate tempy = new GetPsiDate();
         Vector year = tempy.getYear();
         out.print("<option value=0>Все</option>");
          for (int i=0; i<year.size();i++){
                out.print("<option value="+year.get(i).toString()+">"+year.get(i).toString()+"</option>");
            }
          %> 
             </select>
            Тип резонатора
             <select name="Type" id="Type" onchange="getType();">
                       <% 
         Vector type = Nomenklatura_Res.getType();
         out.print("<option value=0>Все</option>");
          for (int i=0; i<type.size();i++){
              Vector temp1=(Vector) type.get(i);
              out.print("<option value="+temp1.get(0).toString()+">"+temp1.get(1).toString()+"</option>");
            }
          %>   
             </select>
            Спецификация
             <select name="Spc" id="Spc">
                 <option value=0> Все</option>
                         <% 
          /*GetSpcRq tempspc = new GetSpcRq();
         Vector spc = tempspc.getSpcS("0");
         out.print("<option value=0>Все</option>");
          for (int i=0; i<spc.size();i++){
              Vector temp1=(Vector) spc.get(i);
              out.print("<option value="+temp1.get(1).toString()+">"+temp1.get(0).toString()+"</option>");
            }
 */
          %>    
             </select>
           <br></br>
           Сортировка
           <select name="Sort">
               <option value="ID">№</option>
               <option value="MSK">МСК</option>
               <option value="Operator">Оператор</option>
               <option value="Dater">Число</option>
               <option value="yearrr">Год</option>
               <option value="mounth">Месяц</option>
               <option value="Spc">Спецификация</option>
               <option value="Machine">Установка</option>
                
           </select>
          Установка
           <select name="Machine" id="Machine">
                             <% 
          GetPsiMachine tempmachine = new GetPsiMachine();
         Vector machine = tempmachine.get();
         out.print("<option value=0>Все</option>");
          for (int i=0; i<machine.size();i++){
              Vector temp1=(Vector) machine.get(i);
              out.print("<option value="+temp1.get(0).toString()+">"+temp1.get(1).toString()+"</option>");
            }
          %>  
                
           </select> 
           
           
             <input type="submit" value="Фильтр" name="Send" />
         </form>
          Страницы 
          <br/>
           <%
       psiData ar = new psiData();
       HashMap<String,String> Filtr = new HashMap<String,String>();
       Filtr.put("Dater", psijournal.getDate());
       Filtr.put("mounth", psijournal.getMounth());
       Filtr.put("yearrr", psijournal.getYear());
       Filtr.put("Machine", psijournal.getMachine());
       Filtr.put("Operator", psijournal.getOperator());
       Filtr.put("Spc", psijournal.getSpc());
                 
       int PN=ar.getPageNumbers(Filtr);
       for (int i=0;i<PN;i++){
       out.println("<a href=MeasurePsiSelect?Psi=6&page="+String.valueOf(i+1)+">"+
               String.valueOf(i+1)+"</a>");
             }
         %> 
        <br>
        <div id="ss1" align="center">
             </br>
          <a class="a_demo_three" href="#" onclick="addRecord();">
                          Добавить  
                        </a>  
                <a>  &nbsp  </a> 
           <a class="a_demo_three1" href="#" onclick="addCode();">
                          Штрих код  
                        </a>      
           <a>  &nbsp  </a> 
           <a class="a_demo_three2" href="#" onclick="addFiltr();">
                          Фильтр  
                        </a>       
             <a>  &nbsp  </a>  
           <a class="a_demo_three3" href="#" onclick="hide();">
                          Скрыть  
                        </a>    
                  
                    <br> 
                    <br>   
                    <br>  
        <div id="addNewRecord" align="center">
               <form name="NewRecord" action="SaveData" method="POST" id="NewRecord">  
                   <div id="addNew" style="display:none">
                       
                    Тип резонатора
             <select name="Type" id="TypePlus" onchange="getTypePlus();">
                       <% 
             out.print("<option value=0>Все</option>");
          for (int i=0; i<type.size();i++){
              Vector temp1=(Vector) type.get(i);
              out.print("<option value="+temp1.get(0).toString()+">"+temp1.get(1).toString()+"</option>");
            }
          %>   
             </select>
           Спецификация
             <select name="Spc" id="SpcPlus" onchange="getSpcPlus();">
                  <option value=0> Все</option>
          <% 
         /* out.print("<option value=0>Все</option>");
           for (int i=0; i<spc.size();i++){
              Vector temp1=(Vector) spc.get(i);
              out.print("<option value="+temp1.get(1).toString()+">"+temp1.get(0).toString()+"</option>");
            }*/
          
          %>    
             </select>
           МСК
             <select name="Msk" id="MSKPlus" onclick="getMskPlus();">
                  <option value=0> Все</option>
          <% 
          /*
          GetMSKRQ mskRQplus = new GetMSKRQ();
          Vector mskPlusValue = mskRQplus.Get("0");
          out.print("<option value=0>Все</option>");
           for (int i=0; i<mskPlusValue.size();i++){
              Vector temp1=(Vector) mskPlusValue.get(i);
              out.print("<option value="+temp1.get(0).toString()+">"+temp1.get(1).toString()+"</option>");
            }
 * */
          %>    
             </select>
             <br>
             <br/>
             Всего
             <input type="text" name="All" value="" size="20" />
             Годные 
             <input type="text" name="Good" value="" size="20" />
             Установка
           <select name="Machine" id="Machine1">
                             <% 
           out.print("<option value=0>Все</option>");
          for (int i=0; i<machine.size();i++){
              Vector temp1=(Vector) machine.get(i);
              out.print("<option value="+temp1.get(0).toString()+">"+temp1.get(1).toString()+"</option>");
            }
          %>  
                
           </select> 
           <br><br/>
           Следующая операция: 
           <select name="Operation" id="Operation">
           <% 
           out.print("<option value=0>Все</option>");
          for (int i=0; i<machine.size();i++){
              Vector temp1=(Vector) machine.get(i);
              out.print("<option value="+temp1.get(0).toString()+">"+temp1.get(1).toString()+"</option>");
            }
          %>  
                
           </select> 
                   </div>
           <div id="BarCode" style="display:none">
               
                           Введите код МСК
                           <input type="text" id="BarCodeInput" name="BarCodeInput" onchange='GetBarCode();' />
                           МСК
                           <input type="text" id="BarCodeInputMSK" name="BarCodeInputMSK"  />
                           <input type="button" id="BarCodeInputMSKButton" value="Поиск" onclick="GetMSKIDByName();"/>
                 
                    <br/><br/>
                           Тип резонатора <input type="text" id="TypeBarCodeText"  name="TypeText"/>
                           Спецификация <input type="text" id="SpcBarCodeText"  name="SpcText"/>
                           МСК <input type="text" id="MSKBarCodeText"  name="MskText"/>
                           <br><br/>
                           <div id="BarCodeData" style="display:none">
                           Тип резонатора <input type="text" id="TypeBarCodeValue"  name="TypeBarCodeValue"/>
                           Спецификация <input type="text" id="SpcBarCodeValue"  name="SpcBarCodeValue"/>
                           МСК <input type="text" id="MSKBarCodeValue"  name="MSKBarCodeValue"/>    
                            <input type="text" id="DataType"  name="DataType"/>     
                           </div>   
                           Всего
             <input type="text" name="AllBarCode" value="" size="20" />
             Годные
             <input type="text" name="GoodBarCode" value="" size="20" />
             Установка
           <select name="MachineBarCode" id="MachineBarCode">
                             <% 
           out.print("<option value=0>Все</option>");
          for (int i=0; i<machine.size();i++){
              Vector temp1=(Vector) machine.get(i);
              out.print("<option value="+temp1.get(0).toString()+">"+temp1.get(1).toString()+"</option>");
            }
          %>  
                
           </select> 
           <br></br>
           Следующая операция: 
           <select name="OperationBarCode" id="OperationBarCode">
           <% 
           out.print("<option value=0>Все</option>");
          for (int i=0; i<machine.size();i++){
              Vector temp1=(Vector) machine.get(i);
              out.print("<option value="+temp1.get(0).toString()+">"+temp1.get(1).toString()+"</option>");
            }
          %>  
                
           </select> 
           </div>
          
             <div id="count" style="display:none">
                 
                 <br></br>
                  
              <input type="submit" value="Записать" name="Send" />    
              <br>
              Расшифровка брака
              <br>
              <%
              GetBrakParameters brak = new GetBrakParameters();
              Vector brakValue = brak.get();
              for (int i=0;i<14;i++){
                 out.println("<select name=N"+(i+1)+" id=N"+(i+1)+">"); 
                 for (int j=0; j<brakValue.size();j++){
                   Vector temp1=(Vector) brakValue.get(j);
                   out.print("<option value="+temp1.get(0).toString()+">"+temp1.get(1).toString()+"</option>");
            }
                 out.println("</select>");  
                 out.println("<input type=text name=Count"+(i+1)+" id=Count"+(i+1)+" onclick='addCountB();'  size=7 />"); 
                 out.println("<br><br>"); 
              }
              
              
              %>
                
              <br>   
             </div>   
             
           <br>
           <br>
          
          </form>   
                    </div> 
       <br>
       <br>
       <br>
        <table border="1" >
            <thead>
                <tr>
                    <th>№ </th>
                    <th>МСК </th>
                    <th>Спецификация </th>
                    <th>Всего    </th>
                    <th>Брак </th>
                    <th>Годные</th>
                    <th>Брак (расшифровка) </th>
                    <th>Выход годных в % </th>
                    <th>Оператор </th>
                    <th>Дата </th>
                    <th>Установка </th>
                    <th>Удалить </th>
                </tr>
            </thead>
            <tbody>
                <%
                 GetPsiJournal jour = new GetPsiJournal();
                 HashMap tb = new HashMap();
                 tb.put("Dater", psijournal.getDate());
                 tb.put("mounth", psijournal.getMounth());
                 tb.put("yearrr", psijournal.getYear());
                 tb.put("Machine", psijournal.getMachine());
                 tb.put("Page", psijournal.getPage());
                 tb.put("Sort", psijournal.getSort());
                 tb.put("Spc", psijournal.getSpc());
                 tb.put("Operator", psijournal.getOperator());
                 tb.put("Type", psijournal.getType());
                 Vector jdata=jour.getTable(tb);
                 
                   int CountAll=0;
                   int CountBad=0;
                   int  CountGood=0;
                   int CountPer=0;                                                                      
                   for (int i=0;i<jdata.size();i++){
                    out.println("<tr>");
                    Vector jtemp = (Vector)jdata.get(i);
                    out.println("<td>"+jtemp.get(0)+"</td>"); 
                    out.println("<td>"+jtemp.get(1)+"</td>"); 
                    out.println("<td>"+jtemp.get(2)+"</td>"); 
                    out.println("<td>"+jtemp.get(5)+"</td>"); 
                    out.println("<td>"+jtemp.get(7)+"</td>"); 
                    out.println("<td>"+jtemp.get(6)+"</td>"); 
                    out.println("<td>"+jtemp.get(8)+"</td>"); 
                    out.println("<td>"+jtemp.get(9)+"</td>");
                    out.println("<td>"+jtemp.get(3)+"</td>"); 
                    out.println("<td>"+jtemp.get(4)+"</td>"); 
                    out.println("<td>"+jtemp.get(10)+"</td>"); 
                    out.println("<td> <a href=DeleteRowPsiJ?ID="+jtemp.get(0)+">Удалить</td>");
                    CountAll=CountAll+Integer.parseInt(jtemp.get(5).toString());
                    CountBad=CountBad+Integer.parseInt(jtemp.get(7).toString());
                    CountGood=CountGood+Integer.parseInt(jtemp.get(6).toString());
                    CountPer=CountPer+Integer.parseInt(jtemp.get(9).toString());
                    
                    out.println("</tr>");                                        
                   }
                 out.println("<tr>");
                 out.println("<td>"+"Всего"+"</td>"); 
                 out.println("<td>"+jdata.size()+"</td>"); 
                 out.println("<td>   </td>");
                 out.println("<td>"+CountAll+"</td>");
                 out.println("<td>"+CountBad+"</td>");
                 out.println("<td>"+CountGood+"</td>");
                 out.println("<td>   </td>");
                 out.println("<td>"+CountPer/jdata.size()+"</td>");
                 out.println("<td>   </td>");
                 out.println("<td>   </td>");
                 out.println("<td>   </td>");
                 out.println("<td>   </td>");
                 out.println("</tr>"); 
               %>                                                                
              
            </tbody>
        </table>
                   <br> 
                   </div> 
     </div>
               
    </body>
    
</html>
