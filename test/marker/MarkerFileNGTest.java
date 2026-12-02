/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package marker;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import static org.testng.Assert.*;
import org.testng.annotations.AfterClass;
import org.testng.annotations.AfterMethod;
import org.testng.annotations.BeforeClass;
import org.testng.annotations.BeforeMethod;
import org.testng.annotations.Test;

/**
 *
 * @author dima
 */
public class MarkerFileNGTest {
    
    public MarkerFileNGTest() {
    }

    @BeforeClass
    public static void setUpClass() throws Exception {
    }

    @AfterClass
    public static void tearDownClass() throws Exception {
    }

    @BeforeMethod
    public void setUpMethod() throws Exception {
    }

    @AfterMethod
    public void tearDownMethod() throws Exception {
    }

 

    /**
     * Тест метод getResonator, класса MarkerFile.
     */
    @Test
    public void testGetResonator() {
        
        System.out.println("getResonator");
        HashMap MSK = new HashMap();
        MSK.put("MSK","123-744");
        MSK.put("Nomenklatura","ОСМ ПМИ РК386М-6ДР-8000К");
        MSK.put("BeginN", "XX0001");
        MSK.put("Laser", "1");
        MarkerFile instance = new MarkerFile();
        List expResult = new ArrayList();
        expResult.add("Scale 1,1.2");
        expResult.add("Power 80");
        expResult.add("Freq 25");
        expResult.add("Speed 150");
        expResult.add("TTFONT \"GOST 2930-62 PART 1\",1.200,2,17,0,0");
        expResult.add("TEXT \"8000К\"");
        expResult.add("VPR 0,-2.5");
        expResult.add("TEXT \"2312\"");
        expResult.add("vpr -3,0");
        expResult.add("circle 0.8,0.8,64");
        expResult.add("vpr 3.0,-0.0");
        expResult.add("vpr 3,0");
        expResult.add("rotate 45");
        expResult.add("box 1,1");
        expResult.add("rotate 0");
        expResult.add("vpr -3.0,-0.0");
        expResult.add("VPR 0,-2.5");
        expResult.add("counter 1,0001,99999,1");
        expResult.add("textcounter 1,4,0,1,,,XX");
        List result = instance.getResonator(MSK);
        for (Object row:result){
            System.out.println(row.toString());
        }
        HashMap draw=instance.getDrawMap();
        assertEquals(result, expResult);
        MSK = new HashMap();
        MSK.put("MSK","23-2175");
        MSK.put("Nomenklatura","РК546Н-135,1644М-IT");
        MSK.put("BeginN", "XX0201");
        MSK.put("Laser", "1");
        instance = new MarkerFile();
        expResult = new ArrayList();
        expResult.add("Scale 1.1,1.2");
        expResult.add("Power 90");
        expResult.add("Freq 20");
        expResult.add("Speed 100");
        expResult.add("TTFONT \"GOST 26.020 PR3_NEW\",0.800,2,17,0,0");
        expResult.add("TEXT \"РК546Н-IT\"");
        expResult.add("VPR 0,-1.3");
        expResult.add("TEXT \"135,1644М\"");
        expResult.add("VPR 0,-1.3");
        expResult.add("TEXT \"2312\"");
        expResult.add("VPR 0,-1.3");
        expResult.add("counter 1,0201,99999,1");
        expResult.add("textcounter 1,4,0,1,,,XX");
        result = instance.getResonator(MSK);
        draw=instance.getDrawMap();
        for (Object row:result){
            System.out.println(row.toString());
        }
        
        assertEquals(result, expResult);
    }





 
    
}
