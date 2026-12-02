/*
 * To change this template, choose Tools | Templates
 * and open the template in the editor.
 */
package servlets.Ugol;

import java.util.HashMap;
import servlets.PageCount;

/**
 *
 * @author User
 */
public class GetUgolPageNumber {
    public  int getPageNumbers(HashMap Filtr){
        int k=0;
        PageCount c = new PageCount("mySql","psi_ugol");
        k=c.getPageCount(Filtr, 200);     
        return k;
    }
}
