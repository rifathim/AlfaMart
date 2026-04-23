/******************************************************************************
 * Product: Adempiere ERP & CRM Smart Business Solution                       *
 * This program is free software; you can redistribute it and/or modify it    *
 * under the terms version 2 of the GNU General Public License as published   *
 * by the Free Software Foundation. This program is distributed in the hope   *
 * that it will be useful, but WITHOUT ANY WARRANTY; without even the implied *
 * warranty of MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.           *
 * See the GNU General Public License for more details.                       *
 * You should have received a copy of the GNU General Public License along    *
 * with this program; if not, write to the Free Software Foundation, Inc.,    *
 * 59 Temple Place, Suite 330, Boston, MA 02111-1307 USA.                     *
 * For the text or an alternative of this public license, you may reach us    *
 * Copyright (C) 2003-2008 e-Evolution,SC. All Rights Reserved.               *
 * Contributor(s): Victor Perez www.e-evolution.com                           *
 *****************************************************************************/
package org.sysnova.hr.process;
//org.eevolution.process.HRCreatePayrollProcess

import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.logging.Level;

import org.compiere.model.X_AD_Org;
import org.compiere.model.X_C_ElementValue;
import org.compiere.process.ProcessInfoParameter;
import org.compiere.process.SvrProcess;
import org.compiere.util.DB;
import org.compiere.util.Env;
import org.eevolution.model.X_HR_Payroll;
import org.sysnova.hr.model.MHRProcess;
import org.sysnova.hr.model.X_HR_Period;
import org.sysnova.hr.model.X_HR_Process;
 
/**
 *  Bank Transfer. Generate two Payments entry
 *  
 *  For Bank Transfer From Bank Account "A" 
 *                 
 *	@author victor.perez@e-evoltuion.com
 *	
 **/
public class HRCreatePayrollProcess extends SvrProcess
{

	
	private int 		p_AD_Client_ID = 0;   			// Client
	private int 		p_HR_Period_ID = 0;   			// Payroll Period
	private int 		p_User2_ID = 0;  
	private int 		p_HR_Payroll_ID = 0;  

	/**
	 *  Prepare - e.g., get Parameters.
	 */
	protected void prepare()
	{
		ProcessInfoParameter[] para = getParameter();
		for (int i = 0; i < para.length; i++)
		{
			String name = para[i].getParameterName();

			if (name.equals("HR_Period_ID"))
				p_HR_Period_ID = para[i].getParameterAsInt();
			else if (name.equals("HR_Payroll_ID"))
				p_HR_Payroll_ID = para[i].getParameterAsInt();
			else
				log.log(Level.SEVERE, "prepare - Unknown Parameter: " + name);
		}
	}	//	prepare

	/**
	 *  Perform process.
	 *  @return Message (translated text)
	 *  @throws Exception if not successful
	 */
	protected String doIt() throws Exception
	{
		String str_loc="";
		if(p_HR_Payroll_ID>0)
		{
			str_loc=" and HR_Payroll_ID="+p_HR_Payroll_ID+" ";
		}
		
		String str="";
		if(p_HR_Period_ID>0 && p_HR_Payroll_ID>0)
		{
			str=" HR_Period_ID= "+p_HR_Period_ID+" and HR_Payroll_ID="+p_HR_Payroll_ID+" ";
		}
		else if(p_HR_Period_ID>0)
		{
			str=" HR_Period_ID= "+p_HR_Period_ID+" ";
		}

		
		int C_DocType_ID=getDocType_ID("Payroll");  
		
		String sql = "SELECT DISTINCT AD_Org_ID,HR_Payroll_ID FROM HR_Employee WHERE (value is not null) and IsActive = 'Y' "
				+ "AND AD_Client_ID = "+getAD_Client_ID()+" AND AD_Org_ID > 0 AND HR_Payroll_ID > 0 "+str_loc+" "
				+ "AND hr_payroll_id NOT IN (SELECT hr_payroll_id FROM HR_Process WHERE AD_Client_ID = "+getAD_Client_ID()+" AND "+str+") "
				+ "ORDER BY AD_Org_ID";
		
		int created = 0;
		PreparedStatement pstmt = null;
		try
		{
			pstmt = DB.prepareStatement (sql, get_TrxName());
			ResultSet rs = pstmt.executeQuery ();
			while (rs.next ())
			{
				int AD_Org_ID = rs.getInt("AD_Org_ID");
				int payroll_id = rs.getInt("HR_Payroll_ID");
				
				X_HR_Payroll payroll=new X_HR_Payroll(getCtx(), payroll_id, get_TrxName());
				X_C_ElementValue ev=new X_C_ElementValue(getCtx(), (int)payroll.get_Value("User2_ID"), get_TrxName());
				
				MHRProcess process = new MHRProcess(getCtx(),0,get_TrxName());
				///process.set_ValueOfColumn("User2_ID", location_id);
				
				X_AD_Org org = new X_AD_Org(getCtx(),AD_Org_ID,get_TrxName());
				X_HR_Period period = new X_HR_Period(getCtx(),p_HR_Period_ID,get_TrxName());
				String name =""+org.getName()+" - "+ev.getName()+" - "+period.getName();
				process.setName(name);
				process.setC_DocType_ID(C_DocType_ID);
				process.setC_DocTypeTarget_ID(C_DocType_ID);
				process.setDateAcct(period.getEndDate());
				process.setDocAction(X_HR_Process.DOCACTION_Complete);
				process.setDocStatus(X_HR_Process.DOCSTATUS_Drafted);
				
				/*sql = "SELECT HR_Payroll_ID  FROM HR_Payroll WHERE IsActive = 'Y' AND AD_Client_ID = "+getAD_Client_ID()+" AND AD_Org_ID = "+AD_Org_ID;
				int HR_Payroll_ID = DB.getSQLValue(get_TrxName(), sql);
				if(HR_Payroll_ID < 1)
					continue;
				*/
				process.setHR_Payroll_ID(payroll_id);
				process.setHR_Period_ID(p_HR_Period_ID);
				///process.setPosted(false);
				process.setProcessing(false);
				process.set_ValueOfColumn("IsTest", true);
				///process.setIsTest(true);
				process.save();
				created++;
			}
			rs.close ();
			pstmt.close ();
			pstmt = null;
		}
		catch (Exception e)
		{
			log.log (Level.SEVERE, sql, e);
		}

			
		//deactivate the process with no employee
		int deactivated = 0;
		sql = "SELECT HR_Process_ID FROM HR_Process p " +
			  " WHERE p.IsActive = 'Y' AND p.AD_Org_ID NOT IN (SELECT DISTINCT AD_Org_ID FROM HR_Employee WHERE AD_Client_ID = "+getAD_Client_ID()+" AND AD_Org_ID > 0)";
		pstmt = null;
		try
		{
			pstmt = DB.prepareStatement (sql, get_TrxName());
			ResultSet rs = pstmt.executeQuery ();
			while (rs.next ())
			{
				int HR_Process_ID = rs.getInt("HR_Process_ID");
				
				X_HR_Process process = new X_HR_Process(getCtx(),HR_Process_ID,get_TrxName());
				process.setIsActive(false);
				process.save();
				deactivated++;
			}
			rs.close ();
			pstmt.close ();
			pstmt = null;

		}
		catch (Exception e)
		{
			log.log (Level.SEVERE, sql, e);
		}
		
		return "@OK@."+created+" Payroll Process Created. Deactivated = "+deactivated;
	}	//	doIt
		
	private int  getDocType_ID(String docname){
		
		int docType_ID=0;
		StringBuffer sql = new StringBuffer("");	
		sql = new StringBuffer("");
		int AD_Client_ID=Env.getAD_Client_ID(Env.getCtx());
		sql.append(
				"SELECT C_DocType_ID FROM C_DocType WHERE AD_Client_ID="+AD_Client_ID
				+" and name like '"+docname+"' and isActive='Y' ");

		log.fine("InvSQL=" + sql.toString());
		
		try
		{
			PreparedStatement pstmt = DB.prepareStatement(sql.toString(), null);
			ResultSet rs = pstmt.executeQuery();
			while (rs.next())
			{
				docType_ID=rs.getInt(1);

			}
		rs.close();
		pstmt.close();
		}
		catch (SQLException ex)
		{
			log.log(Level.SEVERE, sql.toString(), ex);
		}		
		return docType_ID;
	}

}	//	ImmediateBankTransfer
