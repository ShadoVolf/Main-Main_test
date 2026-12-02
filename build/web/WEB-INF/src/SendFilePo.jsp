<%-- 
    Document   : SendFilePo
    Created on : 28.11.2012, 13:47:15
    Author     : User
--%>
<?xml version="1.0" encoding="WINDOWS-1251" standalone="yes"?>
<%@page import="servlets.GetPoSubRazdel"%>
<%@page import="java.util.Vector"%>
<%@page import="servlets.GetPoRazdel"%>
<%@page contentType="text/html;charset=Windows-1251"%>
<!DOCTYPE html>
<html>
    <head>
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

function getSubRazdelPo() {
  createRequest();
  var Razdel = document.getElementById("Razdel").value;
  var url ="GetSubR?Razdel=" + escape(Razdel);
  request.open("GET", url, true);
  request.onreadystatechange = setArray;
  request.send(null);
  }

 function setArray()
 {
     
  if (request.readyState == 4){
      	  var response = request.responseText.split("|");
          var objSel = document.getElementById("SubRazdel");
          clearSelect(objSel);
          for(var i=0; i<response.length/2;i++){
           addOption(objSel,response[2*i+1],response[2*i]);   
          }
 
  }
 }
 
 
 
</script>

        <meta http-equiv="Content-Type" content="text/html; charset=Windows-1251">
        <title>Добавление новой программы</title>
    </head>
    
        
    <body text="#ffffff" bgcolor="#0000ff">
        <h1>
        Добавление новой программы
        </h1>
        <form action="UploadFilesServlet" method="post" enctype="multipart/form-data">
            
            <h3>
             Раздел
            </h3>
            <br>
            <select name="Razdel" id="Razdel" onchange="getSubRazdelPo();">
                    
                    
                <% 
           GetPoRazdel temp1 = new GetPoRazdel();
            Vector rrvec = temp1.getRazdel();
          for (int i=0; i<rrvec.size();i++){
              Vector temp3=(Vector) rrvec.get(i);
              out.print("<option value="+temp3.get(0).toString()+">"+temp3.get(1).toString()+"</option>");
            }
          %>
            </select>
                        <br>
            <h3>
             Подраздел
            </h3>
            <br>
            <select name="SubRazdel"  id="SubRazdel"  >
                       <% 
           GetPoSubRazdel sub = new GetPoSubRazdel();
            Vector subvec = sub.getRazdel("1");
          for (int i=0; i<subvec.size();i++){
              Vector temp4=(Vector) subvec.get(i);
                          
              out.print("<option value="+temp4.get(1).toString()+">"+temp4.get(2).toString()+"</option>");
              
            }
          %>  

            </select>
                 <h3>
             Название
            </h3>
            <input type="text" name="Name" value="" size="50" />
            <br>          
            <h4>
             Версия
            </h4>       
            <input type="text" name="Version" value="" size="50" />            
                
                        <br>

            <textarea name="Note" rows="20" cols="50">
            </textarea>
                                                <br>

        <input name="data" type="file"/><br>

        <input type="submit"/><br>

    </form>

    </body>
</html>
