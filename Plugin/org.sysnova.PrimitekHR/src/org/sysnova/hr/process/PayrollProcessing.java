package org.sysnova.hr.process; 
 	
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.util.logging.Level; 
import org.adempiere.exceptions.AdempiereException; 
import org.compiere.process.ProcessInfoParameter; 
import org.compiere.process.SvrProcess; 
import org.compiere.util.DB;
import org.compiere.util.Trx;
import org.sysnova.hr.model.MHRProcess; 
 	
public class PayrollProcessing extends SvrProcess 
{
        public static final String PARAM_HR_Process_ID = "HR_Process_ID"; 
        Trx trx = null;

        /** Payroll Process */ 
        private int                     m_HR_Process_ID;
         
        @Override 
        protected void prepare() 
        { 
            for (ProcessInfoParameter para : getParameter()) 
            { 
                String name = para.getParameterName(); 
                if (para.getParameter() == null) 
                { 
                        log.fine("Null Parameter: " + name); 
                } 
                else if (name.equals(PARAM_HR_Process_ID)) 
                { 
                        m_HR_Process_ID = para.getParameterAsInt(); 
                } 
                else 
                { 
                        log.log(Level.SEVERE, "Unknown Parameter: " + name); 
                } 
            } 
        } 
         
        @Override 
        protected String doIt() throws Exception  
        {
    		///Stop synchronous payroll processing by Shyamal
      /*  	MPInstance instance = new MPInstance(getCtx(), getAD_PInstance_ID(), null);
        	MProcess    p = new MProcess(getCtx(), instance.getAD_Process_ID(), null);
    		if(p.getValue().equals("HR_PayrollProcessing")){
    			String sql="select count(isprocessing) from AD_PInstance where AD_Process_ID="+p.getAD_Process_ID()+" and isprocessing='Y'";
    			int isRunning=DB.getSQLValue(null,sql);
    			if(isRunning>1){
    				return "This process (HR_PayrollProcessing) is being running by other user. please wait to finish the running process...";
    			}
    		}*/
    		////shyamal
    		
        	String MASSG="";
        	if(m_HR_Process_ID>0){
        		String sqlNoAttendance="select e.value from  hr_process pr "+
                		"join hr_employee e on(pr.hr_payroll_id = e.hr_payroll_id and e.isactive = 'Y') "+
                		" join c_bpartner bp on(e.c_bpartner_id=bp.c_bpartner_id)"+
                		" left outer join hr_attendance att on(pr.hr_period_id = att.hr_period_id and e.hr_employee_id = att.hr_employee_id and att.isactive = 'Y') "+
                	" where pr.hr_process_id = "+m_HR_Process_ID+" and e.isactive='Y' and bp.isactive ='Y' and e.startdate<=enddate "+
                    	" and (coalesce(att.present, 0)+coalesce(unauthorizedabsent,0)+coalesce(weeklyholiday,0)+coalesce(festivalholiday, 0)+coalesce(annualleave, 0)+coalesce(casualleave,"+
                    	" 0)+coalesce(medicalleave, 0)+coalesce(otherleave1, 0)+coalesce(otherleave2,0)+coalesce(maternityleave, 0))"+
                        " <> (select enddate-(case when e.startdate>startdate then e.startdate else startdate end)+1  from hr_period per where per.hr_period_id =pr.hr_period_id) order by e.value";    	
                	
        	/*String sqlNoAttendance="select e.value from  hr_process pr "+
        		"join hr_employee e on(pr.hr_payroll_id = e.hr_payroll_id and e.isactive = 'Y') "+
        		" join c_bpartner bp on(e.c_bpartner_id=bp.c_bpartner_id)"+
        		" left outer join hr_attendance att on(pr.hr_period_id = att.hr_period_id and e.hr_employee_id = att.hr_employee_id and att.isactive = 'Y') "+
        	" where pr.hr_process_id = "+m_HR_Process_ID+" and e.status in('PNT','CT') and bp.isactive ='Y' "+
            	" and (coalesce(att.present+unauthorizedabsent, 0)+coalesce(weeklyholiday,0)+coalesce(festivalholiday, 0)+coalesce(annualleave, 0)+coalesce(casualleave,"+
            	" 0)+coalesce(medicalleave, 0)+coalesce(otherleave1, 0)+coalesce(otherleave2,0)+coalesce(maternityleave, 0))"+
                " <> (select enddate-(case when e.startdate>startdate then e.startdate else startdate end)+1  from hr_period per where per.hr_period_id =pr.hr_period_id) order by e.value";    	
        	*/
        	try{
        	PreparedStatement pstmt15 = null;
    		ResultSet rs15 = null;
    		
    			pstmt15 = DB.prepareStatement(sqlNoAttendance.toString(), get_TrxName());
                rs15 = pstmt15.executeQuery();
                while (rs15.next())
                {
                	String empValue = rs15.getString(1);
                	MASSG=MASSG.concat(empValue).concat(", ");
                }
             
                
                if(pstmt15!=null) pstmt15.close();
                if(rs15!=null) rs15.close();
        	}
        	catch (Exception e) {
    			// TODO: handle exception
    		}
        	   if(!MASSG.equals(""))
           	{
           		return "No Attendance for Employee: "+MASSG;
           		
           	}
        	}
           
            MHRProcess process = new MHRProcess(getCtx(), m_HR_Process_ID, get_TrxName());
            long start = System.currentTimeMillis();    
              
            boolean ok = process.processIt(MHRProcess.ACTION_Complete); 
            process.save();// saveEx           
             
            if (!ok) 
            {
            	if(process.isTest())
            		return "Test run completed for " + process.getName() +" - "+(System.currentTimeMillis()-start) + "ms";
                throw new AdempiereException(process.getProcessMsg()); 
            }
           
             //Increment Processing
          /*  try{
              	// This code is used to automatically call KFG_IncrementCalculation_Testing process which is used to calculate Increment
             KFG_IncrementCalculation_Testing process1 = new KFG_IncrementCalculation_Testing(getCtx(), m_HR_Process_ID, get_TrxName());
             long start2 = System.currentTimeMillis(); 
             process1.prepareIt();  
            
             }  // check transaction is active or not
         catch(Exception ee)
        	  {
        	  }*/
             return "@Processed@ " + process.getName() +" - "+(System.currentTimeMillis()-start) + " ms";           
        } 
       
}
