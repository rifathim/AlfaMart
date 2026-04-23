package org.sysnova.process;

import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.logging.Level;

import org.adempiere.report.jasper.ReportStarter;
import org.adempiere.webui.process.WProcessInfo;
import org.compiere.model.MInventory;
import org.compiere.model.MPInstance;
import org.compiere.model.MPInstancePara;
import org.compiere.model.MProcessPara;
import org.compiere.process.ProcessInfo;
import org.compiere.process.ProcessInfoParameter;
import org.compiere.process.SvrProcess;
import org.compiere.util.DB;
import org.compiere.util.Env;
import org.compiere.util.Trx;
import org.sysnova.model.MInventoryExt;
import org.sysnova.model.MInvoiceExt;

public class PrintReportIU extends SvrProcess {

	private int Record_ID = 0;
	private String Template = "";
	private String reportName = "";
	
	@Override
	protected void prepare() {
		ProcessInfoParameter[] para = getParameter();
		for (int i = 0; i < para.length; i++) {
			String name = para[i].getParameterName();
			if (para[i].getParameter() == null)
				;
			else if (name.equals("Template"))
				Template = para[i].getParameterAsString();
			else
				MProcessPara.validateUnknownParameter(getProcessInfo().getAD_Process_ID(), para[i]);
		}
		Record_ID = getRecord_ID();
	}

	@Override
	protected String doIt() throws Exception {
		if (Record_ID <= 0) {
			throw new Exception("Disposal ID not found");
		}
		MInventoryExt iu = new MInventoryExt(Env.getCtx(), Record_ID, get_TrxName());		
		
		String value = "";
		if(iu.get_Value("ReportNo") != null)
			value = ""+iu.get_Value("ReportNo"); 
		
		if(value.equals("4.4")) {
			reportName = "Mushak-4.4";
		}else if (value.equals("4.5") ) {
			reportName = "Mushak-4.5";
		}else if (value.equals("4.6") ) {
			reportName = "Mushak-4.6";
		}
				
		try{
			printReport(reportName);
			if(!iu.get_ValueAsBoolean("IsPrint"))
				iu.set_ValueOfColumn("IsPrint", true);
			if(!iu.save()) {
				throw new Exception("Disposal not updated.");
			}
		}catch (SQLException e) {
			throw new Exception("No Report Found with Name of '"+reportName+"'. Print Manually.");
		}
		return null;
	}

	private ProcessInfo m_pi = null;
	private int m_AD_Process_ID;
	private String m_Name = null;
	Trx trx1 = null;

	public boolean printReport(String rname) throws Exception {
		//
		m_AD_Process_ID = 0;
		m_Name = null;
		String sql = "SELECT Name, Description, Help, IsReport, ShowHelp,AD_Process_ID FROM AD_Process WHERE value='"
				+ rname + "'";

		try {
			PreparedStatement pstmt = DB.prepareStatement(sql, null);
			ResultSet rs = pstmt.executeQuery();
			if (rs.next()) {
				m_Name = rs.getString(1);
				m_AD_Process_ID = rs.getInt(6);

			}
			rs.close();
			pstmt.close();
		} catch (SQLException e) {
			log.log(Level.SEVERE, sql, e);
			return false;
		}
		if (m_Name == null) {
			throw new Exception("No Report Found with Name of " + rname + ". Print Manually.");
		}

		MPInstance instance = null;
		try {
			instance = new MPInstance(Env.getCtx(), m_AD_Process_ID, 0);
		} catch (Exception e) {
			return false;
		}
		Boolean ok = instance.save();
		Boolean okpara = false;
		MPInstancePara para = null;
		if (ok) {
			
			para = new MPInstancePara(Env.getCtx(), instance.getAD_PInstance_ID(), 0);
			para.setParameterName("Template");
			para.setP_String(Template);
			para.setInfo("Template");
			okpara = para.save();
			
			//log.fine(para.toString());
		} else {
			return false;
		}
		//if (!okpara)
			//return false;
		
		m_pi = null;
		m_pi = new WProcessInfo(m_Name, m_AD_Process_ID);
		m_pi.setAD_User_ID(Env.getAD_User_ID(Env.getCtx()));
		m_pi.setAD_Client_ID(Env.getAD_Client_ID(getCtx()));
		m_pi.setAD_PInstance_ID(instance.getAD_PInstance_ID());
		m_pi.setRecord_ID(Record_ID);
		
		ReportStarter pp = new ReportStarter();
		trx1 = null;
		try {
			trx1 = Trx.get(Trx.createTrxName("printreport"), true);
			pp.startProcess(Env.getCtx(), m_pi, trx1);
		} catch (Exception e) {
			throw new Exception("No Report Found with Name of " + rname + ". Print Manually.");
		} finally {
			trx1.commit();
			trx1.close();
		}
		return true;
	} // init
}
