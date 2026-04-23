package org.sysnova.hr.process;
//org.eevolution.process.HRHistoryProcessing

import java.math.BigDecimal;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.logging.Level; 
	
import org.adempiere.exceptions.AdempiereException; 
import org.adempiere.exceptions.FillMandatoryException; 
import org.compiere.model.MBPartner;
import org.compiere.model.MUser;
import org.compiere.model.X_AD_Org;
import org.compiere.model.X_AD_User;
import org.compiere.model.X_C_BPartner;
import org.compiere.process.ProcessInfoParameter; 
import org.compiere.process.SvrProcess; 
import org.compiere.util.AdempiereUserError;
import org.compiere.util.DB;
import org.compiere.util.Env;
import org.compiere.util.Msg;
import org.compiere.util.Trx;
import org.eevolution.model.X_HR_List;
import org.eevolution.model.X_HR_ListLine;
import org.eevolution.model.X_HR_ListVersion;
import org.eevolution.model.X_HR_Payroll;
import org.sysnova.hr.model.MHRAttribute;
import org.sysnova.hr.model.MHRConcept;
import org.sysnova.hr.model.MHREmployee;
import org.sysnova.hr.model.MHRHistory;
import org.sysnova.hr.model.MHRProcess;
import org.sysnova.hr.model.MHRYear;
import org.sysnova.hr.model.X_HR_Attendance;
import org.sysnova.hr.model.X_HR_Concept;
import org.sysnova.hr.model.X_HR_Employee;
import org.sysnova.hr.model.X_HR_History;
import org.sysnova.hr.model.X_HR_Job;
 
import java.util.Locale;
import java.util.Properties;
import java.util.StringTokenizer;
import java.util.logging.Level;

import org.adempiere.exceptions.AdempiereException;

import org.compiere.db.*;

/**
 *	Payroll History Processing
 *	
 *  @author Nurul Asad @ Sysnova
 *  @Edit Rifat 08 feb 2014 for adempiere3.6 add all throw new AdempiereUserError
 */

public class HRHistoryProcessing  extends SvrProcess
{

	public static final String PROCESS_STATUS_SUCCESS = "OK";
	public static final String PROCESS_STATUS_FAIL = "@Error@";
		
	private String type = "";
	
	private int TO_Organization_ID = 0;
	private int TO_Department_ID = 0;
	private int TO_Job_ID = 0;
	private int HR_List_ID = 0;
	private int TO_HR_Payroll_ID = 0;

	
	/**
	 * 	Prepare
	 */
	
	
	protected void prepare ()
	{
		
		MHRHistory history = new MHRHistory(getCtx(),getRecord_ID(),get_TrxName());
		
		X_HR_Employee e = new X_HR_Employee(getCtx(),history.getHR_Employee_ID(),get_TrxName());
		
		//Update the present position of employee for reporting.
		history.setAD_OrgFrom_ID(e.getAD_Org_ID());
		history.setHR_DepartmentFrom_ID(e.getHR_Department_ID());
		//history.setHR_JobFrom_ID(history.getHR_Job_ID());
		history.setHR_JobFrom_ID(e.getHR_Job_ID());
		
		type = history.getType();
		
		if(type.equals(X_HR_History.TYPE_Increment))
		{}
		if(type.equals(X_HR_History.TYPE_Leave))
		{
			 
		}
		if(type.equals(X_HR_History.TYPE_Transfer) )
		{}
		if(type.equals(X_HR_History.TYPE_Promotion))
		{
			//added by shyamal on 2016-10-02: no need to select depart, it will save current dept.
			history.setHR_Department_ID(e.getHR_Department_ID());
		}
		if(type.equals(X_HR_History.TYPE_Loan))
		{
			/*
			 * Addition in the payroll table is complete. The addition in Concept attribute will be done from the 
			 * doIt() method. 
			 */
		}
		if(!history.save()){
			log.log(Level.SEVERE, "Could not save HR_History Table for prepear Method");
		}
		
	}
	int login_user_ID=Env.getAD_User_ID(Env.getCtx());
	/**
	 * 	Process
	 *	@return info
	 *	@throws Exception
	 */
	//prepare of doIt  @Error@ is returned than it is a failure
	protected String doIt ()
		throws Exception
	{
		MHRHistory history = new MHRHistory(getCtx(),getRecord_ID(),get_TrxName());
		if(history.getHR_Employee_ID() < 1){
			log.saveError("PayrollError","No Employee ID found");
			throw new AdempiereUserError ("No Employee ID found");
		}
		

		/**
		 * add by shyamal on: 10-05-18
		 * full loan amount will be adjusted without payroll process
		 */
		
		if(history.isProcessed() && type.equals(X_HR_History.TYPE_Loan) && (history.getLoanStatus().equals(X_HR_History.LOANSTATUS_InProgress)))
		{
			String msgs="Paid Amount not equal to Loan Amount, Please check the Adjustment Amount";
			
			int user_ID=Env.getAD_User_ID(Env.getCtx());
			X_AD_User user= new X_AD_User(Env.getCtx(), user_ID, get_TrxName());
			String userName=user.getName();
			String userId=user.getValue();
			
			BigDecimal TotalAmt=history.getAdjustmentAmountPaid().add(history.getAdjustmentPaymentCount()).add(history.getInstallmentPaid());
			BigDecimal TotalAdjustment=history.getAdjustmentAmountPaid().add(history.getAdjustmentPaymentCount());
			if(history.getLoanAmount().compareTo(TotalAmt)==0)
			{
				history.setAdjustmentPaymentCount(TotalAdjustment);
				history.setDescription("Adjustment Done By:UserID=".concat(userId+", Name="+userName+", Date="+new Date()+" And Adjusted Amt="+history.getAdjustmentAmountPaid()));
				history.setAdjustmentAmountPaid(Env.ZERO);
				history.setLoanStatus(X_HR_History.LOANSTATUS_Completed);
				history.save();
			}
				
			if(history.getLoanStatus().equals(X_HR_History.LOANSTATUS_Completed))
			{
				msgs="Loan Completed";
			}
			return msgs;
		}
		//end shyamal

		/*
		 * If already processed then do not process it again. We cant put it in prepare it, because prepare it doesn't return anything.
		 */
		if(history.isProcessed())
		{
			log.saveError("PayrollError","History Already Processed");
			throw new AdempiereUserError ("History Already Processed. HR_Employee_ID"+history.getHR_Employee_ID());
		}
	
		if(type.equals(X_HR_History.TYPE_Increment))
		{	
			String msg = validationIncrement(history);
			if(!msg.equals(PROCESS_STATUS_SUCCESS))
				throw new AdempiereUserError (msg+"Check log. HR_Employee_ID"+history.getHR_Employee_ID());
			msg = updateSalary(history);
			if(msg.equals(PROCESS_STATUS_SUCCESS))
			{
				history.setProcessed(true);
				if(!history.save())
				{
					log.saveError("PayrollError","Could not update basic."+history.getHR_Employee_ID());
					throw new AdempiereUserError (msg+" Check log. HR_Employee_ID"+history.getHR_Employee_ID());
				}
				else{
					return "Salary Updated For Employee = "+history.getHR_Employee_ID();
				}
			}
			else 
			{
				log.saveError("PayrollError",msg+" HR_Employee_ID"+history.getHR_Employee_ID());
				throw new AdempiereUserError (msg+"Check log. HR_Employee_ID"+history.getHR_Employee_ID());
			}

		}
		else if(type.equals(X_HR_History.TYPE_Promotion)) //Promotion
		{
			/*
			 * 1.Check the validity of the Promotion By Org,Dept,Job
			 * 2.If New Salary/Increment is given,
			 * Then Check after New Salary/Increment whether it is compatible with new job
			 */
			String status = validationPromotion(history);
			
			if(!status.equals(PROCESS_STATUS_SUCCESS))
				throw new AdempiereUserError (sms+ "HR_Employee_ID"+history.getHR_Employee_ID());
			int n = updatePromotion(history);
			if(n == 1)
			{
				history.setProcessed(true);
				if(!history.save())
				{
					log.saveError("PayrollError","Could not Update History. HR_Employee_ID "+history.getHR_Employee_ID());
					throw new AdempiereUserError (" Could not Update History. HR_Employee_ID"+history.getHR_Employee_ID());
				}
				addLog("Promoted::"+history.getValue());
				return PROCESS_STATUS_SUCCESS+"Promoted::"+history.getValue();
			}
			else 
				throw new AdempiereUserError (" Could not Update History. HR_Employee_ID"+history.getHR_Employee_ID());
		}
		else if(type.equals(X_HR_History.TYPE_Leave)) //Leave
		{

			int allowedLeave = 0;
			//String Processmsg="";
			
			/*String sql = "SELECT qty FROM HR_Leave WHERE HR_Employee_ID = ? AND LeaveType = '"+history.getLeaveType()+"'";
			
			int HR_Leave_ID = DB.getSQLValue(get_TrxName(), sql,history.getHR_Employee_ID());
			if(HR_Leave_ID > 0)//means leave record found
			{
				X_HR_Leave leave = new X_HR_Leave(Env.getCtx(),HR_Leave_ID,get_TrxName());
				
				//  Leave is either half day or full day. other fraction, negative or zero day is invalid 
				
				if(history.getLeaveTaken().signum() != 1) //zero or negative entry
				{
					return PROCESS_STATUS_FAIL+"Zero OR Negative entry for leave days.";
				}
				if((history.getLeaveTaken().remainder(new BigDecimal("0.5"))).compareTo(Env.ZERO) != 0 )
				{
					return PROCESS_STATUS_FAIL+"Enter Integer or multiple of 0.5 for leave days.";
				}*/
				
				///Added by shyamal
			/*	if(history.getLeaveType().equals("ALL") || history.getLeaveType().equals("CLL") || history.getLeaveType().equals("ULL"))
				{
					leave.setTotalLeaveTaken(history.getLeaveTaken());
					leave.save();
					
				history.setProcessed(true);
				history.save();
					///Processmsg= "1";
				}*/
				///end shyamal
				
				// * If Remaining leave is not sufficient, then block the leave application
				
				//sql = "SELECT Col_1 FROM RV_List WHERE Value = '"+X_HR_Concept.TYPE_Absent+"' AND Name = '"+history.getLeaveType()+"'";
				if(!history.getLeaveType().equalsIgnoreCase("OLP") && !history.getLeaveType().equalsIgnoreCase("OLU"))
				{
					
					StringBuffer sql1 = new StringBuffer("");
					sql1.append("SELECT qty FROM hr_leavetype WHERE Value = '"+history.getLeaveType()+"'");
					System.out.println(sql1);
					//allowedLeave = DB.getSQLValue(get_TrxName(), sql);
					PreparedStatement pstmt = DB.prepareStatement(sql1.toString(), null);;
					ResultSet rs = pstmt.executeQuery();
					while(rs.next())
					{
						allowedLeave = rs.getInt(1);
					}
					if(allowedLeave < 0)
						return PROCESS_STATUS_FAIL+"Leave record not found. Create Leave Limit. Value="+X_HR_Concept.TYPE_Absent+". Name="+history.getLeaveType();
				}
				
				Date now = new Date();
				int year = now.getYear() + 1900;
				
				
			String	sql = 	""+
						"SELECT COALESCE(sum(leavetaken),0) FROM hr_history WHERE  HR_Employee_ID = '"+history.getHR_Employee_ID()+"'"+
						" and processed = 'Y' and date_part('year',cast(servicedate as date)) =" +year+
						" and leavetype = '"+history.getLeaveType()+"'"+
						"";
				//BigDecimal TotalLeaveTaken = DB.getSQLValueBD(get_TrxName(), sql , history.getHR_Employee_ID());
				BigDecimal TotalLeaveTaken = DB.getSQLValueBD(get_TrxName(), sql);
				
				//sql = "SELECT TotalLeaveTaken FROM HR_Leave WHERE AD_Client_ID = "+getAD_Client_ID()+" AND HR_Employee_ID = ? AND LeaveType = '"+history.getLeaveType()+"'";
				if(TotalLeaveTaken == null)
				{
					TotalLeaveTaken = Env.ZERO;
				}
				
				if(!history.getLeaveType().equalsIgnoreCase("OLP") && !history.getLeaveType().equalsIgnoreCase("OLU"))
				{
					if(new BigDecimal(allowedLeave).subtract(TotalLeaveTaken.add(history.getLeaveTaken() ) ).signum() < 0 )
					{
						throw new AdempiereUserError (" Not enough leave left from this category. Choose different category. HR_Employee_ID "+history.getHR_Employee_ID());
					}
			    }
			///	leave.setTotalLeaveTaken(leave.getTotalLeaveTaken().add(history.getLeaveTaken()));
			
			history.setProcessed(true);
			if(!history.save())
			{
				log.saveError("PayrollError","Could not Update History. HR_Employee_ID "+history.getHR_Employee_ID());
				throw new AdempiereUserError ("PayrollError","Could not Update History. HR_Employee_ID "+history.getHR_Employee_ID());
			}
			
			return PROCESS_STATUS_SUCCESS;
		///}
		}
		if(type.equals(X_HR_History.TYPE_Loan))
		{
			/*
			 * Add the loan to this employee attribute. 
			 * Assume that a concept with name Loan is already created.
			 * If an employee is already added to an concept, then a new loan type is created. \
			 * Then the attribute is added to this newly created concept.
			 */
			MHREmployee e = new MHREmployee(getCtx(),history.getHR_Employee_ID(),get_TrxName());
			/*
			 * Asad @ Sysnova.
			 * 18 April, 2010
			 * Loan
			 * Loan must be added to the attribute under the concept "Loan" Manually.
			 * Get those loan type concept that does not have an attribute of this employee.
			 */
			
			
			String sql = "(SELECT distinct c.HR_Concept_ID FROM HR_Attribute a RIGHT OUTER JOIN HR_Concept c ON(a.HR_Concept_ID = c.HR_Concept_ID) " +
					" WHERE c.Type = '"+X_HR_History.TYPE_Loan+"' AND c.IsActive='Y') ";/// +
				///	" EXCEPT " +
				///	" (SELECT c.HR_Concept_ID FROM HR_Attribute a JOIN HR_Concept c ON(a.HR_Concept_ID = c.HR_Concept_ID " +
				///	" AND a.C_BPartner_ID = "+e.getC_BPartner_ID()+") WHERE c.Type = '"+X_HR_History.TYPE_Loan+"' AND c.IsActive='Y') " +
				///	" ORDER BY HR_Concept_ID";
			
			int HR_Concept_ID = DB.getSQLValue(get_TrxName(), sql);
			
			if(HR_Concept_ID < 1)
			{
				log.saveError("no loan concept found","");
				throw new AdempiereUserError ("no loan concept found");
			}

			history.setLoanStatus(X_HR_History.LOANSTATUS_InProgress);
			history.setProcessed(true);
			
			if(!history.save())
			{
				log.saveError("PayrollError","Could not Update History. HR_Employee_ID "+history.getHR_Employee_ID());
				throw new AdempiereUserError ("Could not Update History. HR_Employee_ID "+history.getHR_Employee_ID());
			}
			return "Manually Add this Concept";/// (HR_Concept_ID= "+attribute.getHR_Concept_ID()+") to payroll definition";
			
		}// Type Loan
		
		/**
		 * department and designation change part
		 */
		else if(type.equals("DDC"))
		{

			TO_Department_ID = history.getHR_Department_ID();
			TO_Job_ID = history.getHR_Job_ID();

			X_HR_Employee e = new X_HR_Employee(getCtx(),history.getHR_Employee_ID(),get_TrxName());
			
				if(TO_Department_ID > 0 && TO_Department_ID == e.getHR_Department_ID())
				{
						log.saveError("PayrollError","Dept and Job are same as present. Nothing to change.HR_Employee_ID "+history.getHR_Employee_ID());
						sms="Dept and Job are same as present.";
						return sms;
				}
				if(TO_Job_ID > 0 && TO_Job_ID == e.getHR_Job_ID())
				{
					log.saveError("PayrollError","Job are same as present. Nothing to change.HR_Employee_ID "+history.getHR_Employee_ID());
					sms="Job are same as present.";
					return sms;
				}
				if(TO_Department_ID > 0){
					e.setHR_Department_ID(TO_Department_ID);
				}
				if(TO_Job_ID > 0){
					e.setHR_Job_ID(TO_Job_ID);
				}
				if(!e.save())
				{
					log.warning("Could not Inactive Employee From Business Partner. HR_Employee_ID "+history.getHR_Employee_ID());
					throw new AdempiereUserError ("Could not update. HR_Employee_ID "+history.getHR_Employee_ID());
				}
				if(TO_Department_ID == 0){
					history.setHR_DepartmentFrom_ID(0);
				}
				if(TO_Job_ID == 0){
					history.setHR_JobFrom_ID(0);
				}
				history.setProcessed(true);
				if(!history.save())
				{
					log.warning("Could not Update History. HR_Employee_ID "+history.getHR_Employee_ID());
					throw new AdempiereUserError ("Could not Update History. HR_Employee_ID "+history.getHR_Employee_ID());
				}
				return PROCESS_STATUS_SUCCESS;
		}
		else if(type.equals(X_HR_History.TYPE_Transfer)) //Promotion
		{
			String status = validationTransfer(history);
			
			if(!status.equals(PROCESS_STATUS_SUCCESS))
				throw new AdempiereUserError (sms+ "HR_Employee_ID"+history.getHR_Employee_ID());
			String transferStatus = updateTransfer(history);
		if(transferStatus == PROCESS_STATUS_SUCCESS)
			{
				history.setProcessed(true);
				if(!history.save())
				{
					log.saveError("PayrollError","Could not Update History. HR_Employee_ID "+history.getHR_Employee_ID());
					throw new AdempiereUserError (" Could not Update History. HR_Employee_ID"+history.getHR_Employee_ID());
				}
				addLog("Promoted::"+history.getValue());
				return PROCESS_STATUS_SUCCESS+"Promoted::"+history.getValue();
			}
			else 
				throw new AdempiereUserError (" Could not Update History. HR_Employee_ID"+history.getHR_Employee_ID());
		}
		//end
		
		/**
		 * Asad @ Sysnova 
		 * 25 October, 2009
		 * Termination of employee. In this case update the employee status. and make the record processed.
		 */
		if(type.equals(X_HR_History.TYPE_Termination))
		{
			if(history.getHR_Employee_ID() < 1)
				return PROCESS_STATUS_FAIL;
			MHREmployee e = new MHREmployee(getCtx(),history.getHR_Employee_ID(),get_TrxName());
			
			/**
			 * blocked by shyamal on : 27-02-16 
			 * BP should be active 
			 */
		/*	X_C_BPartner bp = new X_C_BPartner(getCtx(),e.getC_BPartner_ID(),get_TrxName());
			bp.setIsActive(false);
			if(!bp.save())
			{
				log.saveError("PayrollError","Could not Inactive Employee From Business Partner. HR_Employee_ID "+history.getHR_Employee_ID());
				throw new AdempiereUserError ("Could not Inactive Employee From Business Partner. HR_Employee_ID "+history.getHR_Employee_ID());
				
			}*/
			
			//inactive all assign attribute for this BP
			DB.executeUpdate("update hr_attribute set isactive='N' where C_BPartner_ID = "+e.getC_BPartner_ID()+"",get_TrxName());
			//end by shyamal
			
			e.setStatus(history.getStatus());
			e.setIsActive(false);
			if(!e.save())
			{
				log.warning("Could not Inactive Employee From Business Partner. HR_Employee_ID "+history.getHR_Employee_ID());
				throw new AdempiereUserError ("Could not Inactive Employee From Business Partner. HR_Employee_ID "+history.getHR_Employee_ID());
			}
			history.setProcessed(true);
			if(!history.save())
			{
				log.warning("Could not Update History. HR_Employee_ID "+history.getHR_Employee_ID());
				throw new AdempiereUserError ("Could not Update History. HR_Employee_ID "+history.getHR_Employee_ID());
			}
			return PROCESS_STATUS_SUCCESS;
			 
		}
		else if(type.equals(X_HR_History.TYPE_Confirmation))
		{
			if(history.getHR_Employee_ID() < 1)
				throw new AdempiereUserError ("Could not find HR_Employee_ID");
			history.setProcessed(true);
			if(!history.save())
			{
				log.warning("Could not Update History");
				throw new AdempiereUserError ("Could not Update History. HR_Employee_ID "+history.getHR_Employee_ID());
			}
			return PROCESS_STATUS_SUCCESS;
			 
		}
		else if(type.equals(X_HR_History.TYPE_ProbationExtend))
		{
			if(history.getHR_Employee_ID() < 1)
				throw new AdempiereUserError ("Could not find HR_Employee_ID. ");
			history.setProcessed(true);
			if(!history.save())
			{
				log.warning("Could not Update History");
				throw new AdempiereUserError ("Could not Update History. HR_Employee_ID "+history.getHR_Employee_ID());
			}
			return PROCESS_STATUS_SUCCESS;
			 
		}

		
		throw new AdempiereUserError ("Does not match any terms and condition. HR_Employee_ID "+history.getHR_Employee_ID());
	}	//	doIt
	
	protected String updateSalary(MHRHistory history) throws Exception
	{
		/*
		 * Change this query like salary selection
		 */
		 String sql = "SELECT HR_Attribute_ID FROM HR_Attribute a INNER JOIN HR_Concept c ON (a.HR_Concept_id = c.HR_Concept_id) " +
			"INNER JOIN HR_Employee e ON(a.C_BPartner_ID = e.C_BPartner_ID) WHERE c.Type = '"+X_HR_Concept.TYPE_Basic+"' AND e.HR_Employee_ID="+history.getHR_Employee_ID();
		int HR_Attribute_ID = DB.getSQLValue(get_TrxName(), sql);
	
		if(HR_Attribute_ID < 1)
		{
			addLog("Basic Salary Not Found "+history.getHR_Employee_ID());
			return "BasicSalaryNotFound";
		}
		if(history.getIncrementAmount().compareTo(Env.ZERO)<=0)
		{
				addLog("No icreament amount defined for"+history.getHR_Employee().getName());
				return "No icreament amount defined for: "+history.getHR_Employee().getName();
		}
		MHRAttribute att = new MHRAttribute(getCtx(),HR_Attribute_ID,get_TrxName());
		if(history.getIncrementType().equals(X_HR_History.INCREMENTTYPE_IncrementAmount))
		{
			att.setAmount(att.getAmount().add(history.getIncrementAmount()));
		}
		else if(history.getIncrementType().equals(X_HR_History.INCREMENTTYPE_IncrementPercentageBasic))
		{
			att.setAmount(att.getAmount().add(att.getAmount().multiply( (history.getIncrementAmount().divide(Env.ONEHUNDRED))))); 
		}

		if(!att.save())
		{
			log.saveError("PayrollError","Could not update basic "+history.getHR_Employee_ID());
			return "BasicSalaryNotUpdate";
		}

		return PROCESS_STATUS_SUCCESS;
	}
	protected String validationIncrement(MHRHistory history)
	{
		
		String sql ="";
		sql = "SELECT HR_Attribute_ID FROM HR_Attribute a INNER JOIN HR_Concept c ON (a.HR_Concept_id = c.HR_Concept_id) " +
				"INNER JOIN HR_Employee e ON(a.C_BPartner_ID = e.C_BPartner_ID) WHERE c.Type = '"+X_HR_Concept.TYPE_Basic+"' AND e.HR_Employee_ID="+history.getHR_Employee_ID();
		int HR_Attribute_ID = DB.getSQLValue(get_TrxName(), sql);
			
		if(HR_Attribute_ID < 1)
		{
			log.saveError("PayrollError", "Basic Salary Not Found.  HR_Employee_ID "+history.getHR_Employee_ID());
			return "BasicSalaryNotFound";
		}
		
		//============by ayesha@12Jan2023
		else {
			MHRAttribute hrAttr = new MHRAttribute(Env.getCtx(), HR_Attribute_ID, get_TrxName());
			if(hrAttr.getAmount().compareTo(history.getPresentSalary()) != 0) {
				log.saveError("PayrollError", "Basic Salary Mismatch.  HR_Employee_ID "+history.getHR_Employee_ID());
				System.out.println("Attr amount: "+hrAttr.getAmount()+", hisotry amount :" +history.getPresentSalary()+"\n");
				return "BasicSalaryMismatch ";
			}
		}
		return PROCESS_STATUS_SUCCESS;
		
	}
	
	private String validationTransfer(MHRHistory history) 
	{
		sms="";
		TO_Organization_ID = history.getAD_TransferToOrg_ID();
		TO_Department_ID = history.getHR_Department_ID();
		TO_Job_ID = history.getHR_Job_ID();
		TO_HR_Payroll_ID = (int)history.get_Value("HR_Payroll_ID");

		if(TO_Organization_ID == 0 && TO_Department_ID == 0 && TO_Job_ID == 0)
		{
			log.saveError("PayrollError","Organization, Dept and Job atleast one must be selected. HR_Employee_ID "+history.getHR_Employee_ID());
			sms="Organization, Dept and Job atleast one must be selected.";
			return PROCESS_STATUS_FAIL;
		}
		X_HR_Employee e = new X_HR_Employee(getCtx(),history.getHR_Employee_ID(),get_TrxName());
		if(TO_Organization_ID == e.getAD_Org_ID())
		{
			log.saveError("PayrollError","Organization is same as present");
			sms="Organization is same as present.";
			return PROCESS_STATUS_FAIL;
		}
		if(TO_Department_ID == e.getHR_Department_ID())
		{
			log.saveError("PayrollError","Department is same as present");
			sms="Department is same as present.";
			return PROCESS_STATUS_FAIL;
		}
		if(TO_Job_ID == e.getHR_Job_ID())
		{
			log.saveError("PayrollError","Designation is same as present");
			sms="Designation is same as present.";
			return PROCESS_STATUS_FAIL;
		}
		if(TO_HR_Payroll_ID == e.getHR_Payroll_ID())
		{
			log.saveError("PayrollError","Payroll is same as present");
			sms="Payroll is same as present.";
			return PROCESS_STATUS_FAIL;
		}
		
		if(TO_Organization_ID == e.getAD_Org_ID())
		{
			if(TO_Department_ID == e.getHR_Department_ID())
			{
				if(TO_Job_ID == e.getHR_Job_ID())
				{
					log.saveError("PayrollError","Organization, Dept and Job are same as present. Nothing to change.HR_Employee_ID "+history.getHR_Employee_ID());
					sms="Organization, Dept and Job are same as present.";
					return PROCESS_STATUS_FAIL;
				}
			}
		}
		
		String sql = "";
		int no = -1;
		if(TO_Organization_ID>0)
			history.setAD_TransferToOrg_ID(TO_Organization_ID);
		if(TO_Department_ID>0)
			history.setHR_Department_ID(TO_Department_ID);
		if(TO_Job_ID>0)
			history.setHR_Job_ID(TO_Job_ID);
		if(TO_HR_Payroll_ID>0)
			history.set_ValueOfColumn("HR_Payroll_ID", TO_HR_Payroll_ID); //set(TO_Department_ID);

		boolean hisSaved=history.save();
		if(!hisSaved)
		{
			log.saveError("PayrollError","Could not Update History. HR_Employee_ID "+history.getHR_Employee_ID());
			sms="Could not Update History.";
			return PROCESS_STATUS_FAIL;
		}
		
		return PROCESS_STATUS_SUCCESS;
		
	}

	private String updateTransfer(MHRHistory history)
	{
		String info = "";
		String sql ="";
		int no = -1;
		X_HR_Employee e = new MHREmployee(getCtx(),history.getHR_Employee_ID(),get_TrxName());
		if(TO_Organization_ID>0)
			e.setAD_Org_ID( TO_Organization_ID);
		if(TO_Department_ID>0)
			e.setHR_Department_ID(TO_Department_ID);
		if(TO_Job_ID>0)
			e.setHR_Job_ID(TO_Job_ID);
		if(TO_HR_Payroll_ID>0)
		{
			e.setHR_Payroll_ID(TO_HR_Payroll_ID);
			e.setUser2_ID(TO_HR_Payroll_ID);
		}
		if(!e.save())
		{
			log.saveError("PayrollError","Could not Update HR_Employee. HR_Employee_ID "+history.getHR_Employee_ID());
			info = "Could not Update History.";
			return PROCESS_STATUS_FAIL;
		}
		
		sql = "UPDATE HR_Attribute attr SET AD_Org_ID = "+TO_Organization_ID+" WHERE attr.AD_Client_ID = "+getAD_Client_ID()+" AND attr.C_BPartner_ID = "+e.getC_BPartner_ID()+" AND exists(select 1 from hr_concept c where c.hr_concept_id = attr.hr_concept_id and c.isEmployee = 'Y') ";
		no = DB.executeUpdate(sql, get_TrxName());
		info += "; "+no+" Attribute updated";
		if(!e.save() && no<=0)
			return PROCESS_STATUS_FAIL;
		return PROCESS_STATUS_SUCCESS;
	}
	
	
	String sms="";
	private String validationPromotion(MHRHistory history)
	{
		 sms="";
		X_HR_Employee e = new MHREmployee(getCtx(),history.getHR_Employee_ID(),get_TrxName());
		if(history.getAD_TransferToOrg_ID() == 0)
			history.setAD_TransferToOrg_ID(e.getAD_Org_ID() ); 
		if(e.getAD_Org_ID() != history.getAD_TransferToOrg_ID())
		{
			addLog("Promotion must be in same Organization");
			sms= "Promotion must be in same Organization. HR_Employee_ID "+history.getHR_Employee_ID();
			return PROCESS_STATUS_FAIL;
		}
		if(history.getHR_Department_ID() < 1)
		{
			sms= "No Department Defined. HR_Employee_ID "+history.getHR_Employee_ID();
			return PROCESS_STATUS_FAIL;
		}
		if(history.getHR_Job_ID() < 1)
		{
			sms= "New designation not Defined. HR_Employee_ID "+history.getHR_Employee_ID();
			return PROCESS_STATUS_FAIL;
		}
		if(e.getHR_Job_ID() == history.getHR_Job_ID())
		{
			if(e.getHR_Department_ID() == history.getHR_Department_ID())
			{
				addLog("Destination and Department are same as Present. Nothing to change");
				sms= "Destination and Department are same as Present. Nothing to change. HR_Employee_ID "+history.getHR_Employee_ID();
				return PROCESS_STATUS_FAIL;
			}
		}
		BigDecimal ProposedSalary = Env.ZERO;
		int HR_Attribute_ID = 0;
		String sql = "SELECT HR_Attribute_ID FROM HR_Attribute a INNER JOIN HR_Concept c ON (a.HR_Concept_ID = c.HR_Concept_ID) " +
		" INNER JOIN HR_Employee e ON(a.C_BPartner_ID = e.C_BPartner_ID) " +
		" WHERE c.Type = '"+X_HR_Concept.TYPE_Basic+"' AND e.HR_Employee_id = "+history.getHR_Employee_ID();

		HR_Attribute_ID = DB.getSQLValue(get_TrxName(), sql);
		if(HR_Attribute_ID < 1)
		{
			addLog("No Basic Salary Attribute Defined");
			sms= "No Basic Salary Attribute Defined. HR_Employee_ID "+history.getHR_Employee_ID();
			return PROCESS_STATUS_FAIL;
		}
		if(history.getHR_Job_ID() < 1)
		{
			addLog("No Job Defined");
			sms= "No Job Defined. HR_Employee_ID "+history.getHR_Employee_ID();
			return PROCESS_STATUS_FAIL;
		}
		return PROCESS_STATUS_SUCCESS;
	}

	public int updatePromotion(MHRHistory history)
	{
		/** Actually change the Job */
		MHREmployee e = new MHREmployee(getCtx(),history.getHR_Employee_ID(),get_TrxName());
		e.setHR_Job_ID(history.getHR_Job_ID());
		if(!e.save())
		{
			log.saveError("PayrollError","Could not Update HR_Job_ID. HR_Employee_ID "+history.getHR_Employee_ID());
			return -1;
		}
		return 1;
	}
	private String bPartnerOwnership (int p_C_BPartner_ID,int p_AD_Org_ID)
	{
		/**
		 * This method is originally written in 
		 * org.compiere.process.OrgOwnership.java
		 */
		log.info ("C_BPartner_ID=" + p_C_BPartner_ID);
			
		String set = " SET AD_Org_ID=" + p_AD_Org_ID;
		set += " WHERE C_BPartner_ID=" + p_C_BPartner_ID;
		set += " AND AD_Client_ID=" + getAD_Client_ID() + " AND AD_Org_ID > 0 AND AD_Org_ID<>" + p_AD_Org_ID;
		log.fine("bPartnerOwnership - " + set);

		//	BPartner
		String sql = "UPDATE C_BPartner x " + set;
		int no = DB.executeUpdate(sql, get_TrxName());
		
		//	Acct xxx
		sql = "UPDATE C_BP_Customer_Acct x " + set;
		no = DB.executeUpdate(sql, get_TrxName());
		//addLog (0,null, new BigDecimal(no), Msg.translate(getCtx(), "C_AcctSchema_ID"));
		sql = "UPDATE C_BP_Employee_Acct x " + set;
		no = DB.executeUpdate(sql, get_TrxName());
		//addLog (0,null, new BigDecimal(no), Msg.translate(getCtx(), "C_AcctSchema_ID"));
		
		sql = "UPDATE C_BP_Vendor_Acct x " + set;
		no = DB.executeUpdate(sql, get_TrxName());
		//addLog (0,null, new BigDecimal(no), Msg.translate(getCtx(), "C_AcctSchema_ID"));
		
		//	Location
		sql = "UPDATE C_BPartner_Location x " + set;
		no = DB.executeUpdate(sql, get_TrxName());
		//addLog (0,null, new BigDecimal(no), Msg.translate(getCtx(), "C_BPartner_Location_ID"));

		//	Contcat/User
		sql = "UPDATE AD_User x " + set;
		no = DB.executeUpdate(sql, get_TrxName());
		//addLog (0,null, new BigDecimal(no), Msg.translate(getCtx(), "AD_User_ID"));
		
		//	BankAcct
		sql = "UPDATE C_BP_BankAccount x " + set;
		no = DB.executeUpdate(sql, get_TrxName());
		//addLog (0,null, new BigDecimal(no), Msg.translate(getCtx(), "C_BP_BankAccount_ID"));

		return " Business partner data updated";
	}	//	bPartnerOwnership

	//added by Tarif

	// ############# created for mleaveapplication same as doit function
	public String leaveAppDoIt(Properties ctx, int recordId, String trxName)
			throws Exception {

		// Added by ayesha from HRHistoryProcessing1
		int allowedLeave = 0;
		String Processmsg = "";
		X_HR_Employee emp = null;
		Date Sdate1 = null;
		String empStatus = "";
		// end-----------------
	
		MHRHistory history = new MHRHistory(ctx, recordId, trxName);
		
		boolean need_to_check_days_limit = true;
		if(history.getLeaveType().equalsIgnoreCase("SLV")) {
			need_to_check_days_limit = false;
		}
				
		int ad_client_id = 0;
		if (history.getHR_Employee_ID() < 1) {
			log.saveError("PayrollError", "No Employee ID found");
			throw new AdempiereUserError("No Employee ID found");
		} else {
			emp = new X_HR_Employee(ctx, history.getHR_Employee_ID(), trxName);
			empStatus = emp.getStatus();
			
			// Update the present position of employee for reporting.
			history.setAD_OrgFrom_ID(emp.getAD_Org_ID());
			ad_client_id = emp.getAD_Client_ID();
			history.setHR_DepartmentFrom_ID(emp.getHR_Department_ID());
			history.setHR_JobFrom_ID(emp.getHR_Job_ID());

			type = history.getType();

			if (type.equals(X_HR_History.TYPE_Leave)) {

				BigDecimal i = history.getLeaveTaken();

				long i1 = Math.round(i.floatValue()); // changed in 22sep by priyanka
				long i2 = i1 - 1;

				Sdate1 = new Date(history.getServiceDate().getTime() + (i2 * 86400 * 1000));
			}
			if (!history.save()) {
				log.log(Level.SEVERE, "Could not save HR_History Table for prepear Method");
				throw new AdempiereUserError("Could not create HR_Leave Table for prepear Method");
			}

		}

		if (history.isProcessed()) {
			log.saveError("PayrollError", "History Already Processed");
			throw new AdempiereUserError("History Already Processed. HR_Employee_ID" + history.getHR_Employee_ID());
		}

		if (type.equals(X_HR_History.TYPE_Leave)) // Leave
		{

			history.setProcessed(true);
			if (!history.save()) {
				return PROCESS_STATUS_FAIL + "history not saved";
			}

			Processmsg = "1";

			if (history.getLeaveTaken().signum() != 1) // zero or negative entry
			{
				return PROCESS_STATUS_FAIL + "Zero OR Negative entry for leave days.";
			}
			if ((history.getLeaveTaken().remainder(new BigDecimal("0.5"))).compareTo(Env.ZERO) != 0) {
				return PROCESS_STATUS_FAIL + "Enter Integer or multiple of 0.5 for leave days.";
			}

			/// Added by shyamal
			if (history.getLeaveType().equals("ALL") || history.getLeaveType().equals("CLL")
					|| history.getLeaveType().equals("ULL")) {
				history.setProcessed(true);
				if (!history.save()) {
					return PROCESS_STATUS_FAIL + "history not saved";
				}

				Processmsg = "1";
			}

			if (need_to_check_days_limit) {

				StringBuffer sql1 = new StringBuffer("");
				sql1.append(  "	SELECT hl.LeaveFrequencyType, hrl.Frequency "
						+ " from\n"
						+ "		t_hr_leavetype hl\n"
						+ " join T_HR_LeaveTypeLine hrl on ( hl.t_hr_leavetype_ID = hrl.t_hr_leavetype_ID ) \n" + "	where \n"
						+ "		hl.isactive ='Y' and hrl.isactive ='Y' \n" + " and hrl.employmentstatus = '" + empStatus + "'  \n"
						+ "  and hl.Value = '" + history.getLeaveType() + "' "
								+ " ");
				System.out.println(sql1);
				PreparedStatement pstmt = DB.prepareStatement(sql1.toString(), null);
				ResultSet rs = pstmt.executeQuery();
				while (rs.next()) {
					//allowedLeave = rs.getInt(1);
				}
				
				//if (allowedLeave < 0)
					//return PROCESS_STATUS_FAIL + "Leave record not found. Create Leave Limit. Value=" + X_HR_Concept.TYPE_Absent + ". Name=" + history.getLeaveType();
			}

			Date now = new Date();
			int year = now.getYear() + 1900;

			String sql = "" + "SELECT COALESCE(sum(leavetaken),0) FROM hr_history WHERE  HR_Employee_ID = '"
					+ history.getHR_Employee_ID() + "'"
					+ " and processed = 'Y' and date_part('year',cast(servicedate as date)) =" + year
					+ " and leavetype = '" + history.getLeaveType() + "'" + "";
			BigDecimal TotalLeaveTaken = DB.getSQLValueBD(get_TrxName(), sql);

			if (TotalLeaveTaken == null) {
				TotalLeaveTaken = Env.ZERO;
			}

			if (need_to_check_days_limit) {
				if (new BigDecimal(allowedLeave).subtract(TotalLeaveTaken.add(history.getLeaveTaken())).signum() < 0) {
					//Processmsg = "01";
				}
			}

			java.sql.Timestamp minentry = history.getServiceDate(); // priyanka@jul10,2013 for leave entry in
			// hr_hoswsummery table
			String Des = history.getDescription();

			String sqld = null;
			sqld = "delete from HR_HOSwSummery where work_no= '" + emp.getValue() + "'" + "  and trunc(minentry) = '"
					+ history.getServiceDate() + "'" + "  and late = '" + history.getLeaveType() + "'";
			PreparedStatement pst3 = DB.prepareStatement(sqld);
			try {
				pst3.executeUpdate();
				pst3.close();
			} catch (SQLException e1) {
				e1.printStackTrace();
			}

			if (Des == null)
				Des = "";
			Timestamp createddate = new Timestamp(System.currentTimeMillis());

			if (Des.contains("'")) {
				Des = Des.replaceAll("'", "");
			}
		 
			/////////////////////////// for attendance//////////////////

			if (history.getLeaveTaken().equals(new BigDecimal(.5))) {

				sql = "select minentry,maxentry from hr_hoswsummery where trunc(minentry) = '" + minentry
						+ "' and work_no='" + emp.getValue()
						+ "' and late not like '%LV%'  and late not like '%MAL%' and late not like '%OL%' ";
				PreparedStatement pst1 = DB.prepareStatement(sql);
				System.out.println("\nExecuting query: " + sql);
				try {
					ResultSet rset = pst1.executeQuery();
					if (rset.next()) {
						java.sql.Timestamp cminentry = rset.getTimestamp(1);
						java.sql.Timestamp cmaxentry = rset.getTimestamp(2);
						String time11 = null;

						String name = getDayName(cminentry, Locale.US);
						SimpleDateFormat formatter = new SimpleDateFormat("yyyy-MM-dd HHmmss");
						String dt2 = formatter.format(cminentry);
						BigDecimal point = Env.ZERO;

						StringTokenizer strt = new StringTokenizer(dt2, " ");
						while (strt.hasMoreTokens()) {
							String date11 = strt.nextToken();
							time11 = strt.nextToken();

						}
						Integer j = Integer.parseInt(time11);
						if (Des != null) {
							if (Des.startsWith("1")) {
								Des = "No";
							}
							if (Des.startsWith("2")) {
								Des = "No";
							}
						}
						sql = "update hr_hoswsummery set point = '" + point + "',late = '" + Des
								+ "' where trunc(minentry) = '" + minentry + "' and work_no='" + emp.getValue()
								+ "' and late not like '%LV%'  and late not like '%MAL%' and late not like '%OL%'";
						PreparedStatement pst2 = DB.prepareStatement(sql);
						System.out.println("\nExecuting query: " + sql);
						pst2.executeUpdate();
					}

				} catch (SQLException e) {
					// TODO Auto-generated catch block
					e.printStackTrace();
				}
			}

			/////////////////////////////////

			history.setProcessed(true);
			if (!history.save())
				return PROCESS_STATUS_FAIL + "leave not saved";

			Processmsg = "1";

			// ----------------update leave
			int k = 0;
			String LeaveType = history.getLeaveType();
			Timestamp startDate = history.getServiceDate();
			if (Processmsg.compareTo("1") == 0) {
				if (LeaveType.equals("ALL") || LeaveType.equals("CLL") || LeaveType.equals("ULL")) {
					k = 1;
				} else {
					k = Update_Leave(emp.getHR_Employee_ID(), startDate, LeaveType, trxName, history.getHR_History_ID(),
							history.getAD_Org_ID());
				}
				if (k != 0) {
				} else {
					return PROCESS_STATUS_FAIL;
				}
			} else if (Processmsg.compareTo("01") == 0) {
				return PROCESS_STATUS_FAIL;
				// return;
			} else {
				return PROCESS_STATUS_FAIL;
			}
			return PROCESS_STATUS_SUCCESS;
		}

		throw new AdempiereUserError(
				"Does not match any terms and condition. HR_Employee_ID " + history.getHR_Employee_ID());
	}
	//End tarif
		
	//---from HRHistoryProcessing
	public static final String getDayName(final java.sql.Timestamp minentry, final java.util.Locale locale)
	{
		SimpleDateFormat df = new SimpleDateFormat("EEEE", locale);
		return df.format(minentry);
	}

	private int Update_Leave(int HR_Employee_ID, Timestamp startDate, String LeaveType, String trxName,
			int HR_Attribute_ID, int AD_Org_ID) throws SQLException {
		StringBuffer sql = new StringBuffer("");
		PreparedStatement pstmt = null;
		ResultSet rs = null;
		ResultSet rs1 = null;
		ResultSet rs2 = null;
		ResultSet rs3 = null;
		ResultSet rs4 = null;
		Integer HR_Period_ID = 0;
		Timestamp startdate = null;
		Timestamp enddate = null;
		BigDecimal present = Env.ZERO;
		boolean active = true;
		PreparedStatement sql1;
		int HR_Attendance_ID = 0;

		if (HR_Employee_ID > 0) {
			sql = new StringBuffer("");
			sql.append("SELECT hr_period_id,startdate,enddate from hr_period where cast('" + startDate
					+ "' as date) between cast(startdate as date) and cast(enddate as date)");
			System.out.println(sql);
			pstmt = DB.prepareStatement(sql.toString(), null);
			rs1 = pstmt.executeQuery();

			if (rs1.next()) {
				HR_Period_ID = rs1.getInt(1);
				startdate = rs1.getTimestamp(2);
				enddate = rs1.getTimestamp(3);
			}
			rs1.close();
			pstmt.close();

			if (HR_Period_ID > 0) {
				String sqld = ("SELECT HR_Attendance_ID FROM HR_Attendance WHERE HR_EMPLOYEE_ID = '" + HR_Employee_ID
						+ "'" + " AND HR_PERIOD_ID = '" + HR_Period_ID + "'");
				System.out.println(sqld);
				pstmt = DB.prepareStatement(sqld.toString());
				rs2 = pstmt.executeQuery();
				if (rs2.next()) {
					HR_Attendance_ID = rs2.getInt(1);
					System.out.println("HR_Attendance_ID " + HR_Attendance_ID);

				}
				pstmt.close();
				rs2.close();

				if (HR_Attribute_ID != 0) {
					X_HR_History HRHistory = new X_HR_History(Env.getCtx(), HR_Attribute_ID, trxName);
					present = HRHistory.getLeaveTaken();
					String LType = HRHistory.getLeaveType();
				}

				if (HR_Attendance_ID > 0) {
					X_HR_Attendance HRAttendance = new X_HR_Attendance(Env.getCtx(), HR_Attendance_ID, trxName);
					System.out.println("object created");

					if (LeaveType.contains("CLV")) {

						HRAttendance.setCasualLeave((HRAttendance.getCasualLeave()).add(present));

					} else if (LeaveType.contains("MLV")) {

						HRAttendance.setMedicalLeave((HRAttendance.getMedicalLeave()).add(present));

					} else if (LeaveType.contains("ALV")) {

						HRAttendance.setAnnualLeave((HRAttendance.getAnnualLeave()).add(present));

					}

					else if (LeaveType.contains("Unauthorized Absent")) {

						HRAttendance.setUnauthorizedAbsent((HRAttendance.getUnauthorizedAbsent()).add(present));
					}

					else if (LeaveType.contains("OLP")) {

						HRAttendance.setOtherLeave1((HRAttendance.getOtherLeave1()).add(present));

					}
					else if (LeaveType.contains("OLU")) {

						HRAttendance.setOtherLeave2((HRAttendance.getOtherLeave2()).add(present));
					} else if (LeaveType.contains("MAL")) {

						HRAttendance.setMaternityLeave((HRAttendance.getMaternityLeave()).add(present));

					}
					
					if ((!LeaveType.equals("ALL") && !LeaveType.equals("CLL") && !LeaveType.equals("ULL"))) {
						BigDecimal remUnAuthAbsent = Env.ZERO;
						if (HRAttendance.getUnauthorizedAbsent().compareTo(Env.ZERO) == 1) {
							remUnAuthAbsent = HRAttendance.getUnauthorizedAbsent().subtract(present);
						}

						if (remUnAuthAbsent.compareTo(Env.ZERO) == -1) {
							HRAttendance.setUnauthorizedAbsent(Env.ZERO);
						} else {
							HRAttendance.setUnauthorizedAbsent(remUnAuthAbsent);
						}
					}

					Boolean is_Save = HRAttendance.save();
					if (is_Save == false)
						throw new AdempiereException("Data Not Updated in HR_Attendance For employee" + rs.getInt(1));
					else
						// FDialog.info(m_WindowNo, form, "Message ","Leave updated For Employee
						// Attendance ID "+HRAttendance.getHR_Attendance_ID());
						return HRAttendance.getHR_Attendance_ID();

				} else {
					System.out.println("----------Attendance Processing----------");
					X_HR_Attendance HRAttendance = new X_HR_Attendance(Env.getCtx(), 0, trxName);

					HRAttendance.setAD_Org_ID(AD_Org_ID);
					HRAttendance.setIsActive(active);
					HRAttendance.setHR_Period_ID(HR_Period_ID);
					HRAttendance.setHR_Employee_ID(HR_Employee_ID);
					String value = "";
					if (HR_Employee_ID != 0) {
						sql = new StringBuffer("");
						sql.append("select sex,value from HR_Employee where HR_Employee_ID='" + HR_Employee_ID + "'");
						System.out.println("getLeaveList sql.toString()$$$$$$$$$$$$::" + sql.toString());
						try {
							pstmt = DB.prepareStatement(sql.toString(), null);
							ResultSet rS = pstmt.executeQuery();
							while (rS.next()) {

								value = rS.getString(2); // rs1
							}
							rS.close();
							pstmt.close();

						} catch (SQLException e1) {
							// TODO Auto-generated catch block
							e1.printStackTrace();

						}

					}
					HRAttendance.setValue(value);
					HRAttendance.setProcessing(false);
					if (LeaveType.contains("CLV")) {
						HRAttendance.setCasualLeave((HRAttendance.getCasualLeave()).add(present));
					} else if (LeaveType.contains("MLV")) {
						HRAttendance.setMedicalLeave((HRAttendance.getMedicalLeave()).add(present));
					} else if (LeaveType.contains("ALV")) {
						HRAttendance.setAnnualLeave((HRAttendance.getAnnualLeave()).add(present));
					}
					else if (LeaveType.contains("Unauthorized Absent")) {
						HRAttendance.setUnauthorizedAbsent((HRAttendance.getUnauthorizedAbsent()).add(present));
					} else if (LeaveType.contains("OLP")) {
						HRAttendance.setOtherLeave1((HRAttendance.getOtherLeave1()).add(present));
					}
					else if (LeaveType.contains("OLU")) {
						HRAttendance.setOtherLeave2((HRAttendance.getOtherLeave2()).add(present));
					}
					else if (LeaveType.contains("MAL")) {
						HRAttendance.setMaternityLeave((HRAttendance.getMaternityLeave()).add(present));
					}

					Boolean is_Save = HRAttendance.save();

					if (is_Save == false)
						throw new AdempiereException("Data not inserted in HR_Attendance For employee" + rs.getInt(1));
					else
						return HRAttendance.getHR_Attendance_ID();
				}
			} else {
				return 0;
			}
		}
		return 0;
	}
}