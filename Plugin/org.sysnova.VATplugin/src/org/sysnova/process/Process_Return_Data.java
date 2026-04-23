package org.sysnova.process;

import java.math.BigDecimal;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.Vector;

import org.adempiere.exceptions.DBException;
import org.adempiere.webui.window.FDialog;
import org.compiere.model.MPeriod;
import org.compiere.process.ProcessInfoParameter;
import org.compiere.process.SvrProcess;
import org.compiere.util.DB;
import org.compiere.util.Env;
import org.compiere.util.Msg;
import org.sysnova.model.X_T_ReturnFormData;
import org.sysnova.model.X_T_VDS;

public class Process_Return_Data extends SvrProcess {

	private int p_C_Period_ID = 0;
	private int p_AD_Org_ID = 0;
	private int p_AD_Client_ID = 0;
	private MPeriod pr = null;
	private int T_ReturnFormData_ID = 0;
	private boolean IsCommit = true;
	// account code
	private String accCodeFirst = "1/1133";
	private String accCodeSecond = "";
	private String accCodeThird = "";
	//

	@Override
	protected void prepare() {
		for (ProcessInfoParameter para : getParameter()) {
			if (para.getParameterName().equals("C_Period_ID"))
				p_C_Period_ID = para.getParameterAsInt();
			if (para.getParameterName().equals("AD_Org_ID"))
				p_AD_Org_ID = para.getParameterAsInt();
			else
				log.info("Parameter not found " + para.getParameterName());
		}
	}

	public void prepare(int C_Period_ID, int AD_Org_ID) throws Exception {
		p_C_Period_ID = C_Period_ID;
		p_AD_Org_ID = AD_Org_ID;
		doIt();
	}

	@Override
	protected String doIt() throws Exception {
		p_AD_Client_ID = Env.getAD_Client_ID(Env.getCtx());

		if (p_C_Period_ID > 0) {

			pr = new MPeriod(Env.getCtx(), p_C_Period_ID, null);

			String sql = "";
			T_ReturnFormData_ID = 0;

			IsCommit = true;
			
			getAccountCode();

			if (p_AD_Org_ID > 0) {
				sql = "Select coalesce(T_ReturnFormData_ID,0) from T_ReturnFormData where C_Period_ID = "
						+ p_C_Period_ID + " and AD_Org_ID = " + p_AD_Org_ID + " and isActive ='Y' ";
				T_ReturnFormData_ID = DB.getSQLValue(null, sql);

				setData(p_AD_Org_ID);
			} else {
				ArrayList allorgList = getOrgList();
				for (int i = 0; i < allorgList.size(); i++) {
					p_AD_Org_ID = (Integer) allorgList.get(i);

					sql = "Select coalesce(T_ReturnFormData_ID,0) from T_ReturnFormData where C_Period_ID = "
							+ p_C_Period_ID + " and AD_Org_ID = " + p_AD_Org_ID + " and isActive ='Y' ";
					T_ReturnFormData_ID = DB.getSQLValue(null, sql);

					setData(p_AD_Org_ID);
				}
			}
		}

		if (IsCommit) {
			//this.commit();
			return "Data Saved.";
		}
		return null;
	}

	private HashMap accountCodeMap = new HashMap();
	private void getAccountCode() {
		accountCodeMap.clear();
		
		String sql = "select ta.noteno,ta.value from t_accountcode ta where ta.noteno is not null ";

		PreparedStatement pstmt = null;
		ResultSet rs = null;
		try {
			pstmt = DB.prepareStatement(sql, get_TrxName());
			rs = pstmt.executeQuery();
			while (rs.next()) {
				accountCodeMap.put(rs.getString(1),rs.getString(2));
			}
		} // try
		catch (SQLException ex) {
			throw new DBException(ex);
		} finally {
			DB.close(rs, pstmt);
			rs = null;
			pstmt = null;
		}		
	}

	private ArrayList getOrgList() {
		ArrayList data = new ArrayList();

		String sql = "select ad_org_ID from ad_org where ad_client_ID = " + p_AD_Client_ID;

		PreparedStatement pstmt = null;
		ResultSet rs = null;
		try {
			pstmt = DB.prepareStatement(sql, get_TrxName());
			rs = pstmt.executeQuery();
			while (rs.next()) {
				data.add(rs.getInt(1));
			}
		} // try
		catch (SQLException ex) {
			throw new DBException(ex);
		} finally {
			DB.close(rs, pstmt);
			rs = null;
			pstmt = null;
		}
		return data;
	}

	private void setData(int AD_Org_ID) {
		p_AD_Org_ID = AD_Org_ID;

		X_T_ReturnFormData rd = new X_T_ReturnFormData(Env.getCtx(), T_ReturnFormData_ID, null);
		if (rd.isSubmitted()) {
			throw new IllegalArgumentException("Recod already Submitted.");
		}
		
		String sql = "select coalesce(tc.value ,'') from t_circleoffice tc  "
					+ "	where tc.ad_org_id = "+p_AD_Org_ID+" fetch first row only ";
		accCodeSecond = DB.getSQLValueString(null, sql, new Object[] {});

		getBINData();
		getInvoiceData();
		getAdjustmentData();
		getVDSData();
		getPaymentData();
		getATData();
		getUserInfo();
		clearExistingData();
		setPartData();
	}

	private void clearExistingData() {

		X_T_ReturnFormData rd = new X_T_ReturnFormData(Env.getCtx(), T_ReturnFormData_ID, get_TrxName());
		rd.setAD_Org_ID(0);

		rd.setTaxID("");
		rd.setTaxpayer("");
		rd.setAddress("");
		rd.setReference("");
		rd.setEconomicActivity("");

		// part 2
		rd.setC_Period_ID(0);
		rd.setReturnType("MR");
		rd.setDateTrx(null);

		// part 3
		rd.setNote1_Value(Env.ZERO);
		rd.setNote1_SD(Env.ZERO);
		rd.setNote1_VAT(Env.ZERO);

		rd.setNote2_Value(Env.ZERO);
		rd.setNote2_SD(Env.ZERO);
		rd.setNote2_VAT(Env.ZERO);

		rd.setNote3_Value(Env.ZERO);
		rd.setNote3_SD(Env.ZERO);
		rd.setNote3_VAT(Env.ZERO);

		rd.setNote4_Value(Env.ZERO);
		rd.setNote4_SD(Env.ZERO);
		rd.setNote4_VAT(Env.ZERO);

		rd.setNote5_Value(Env.ZERO);
		rd.setNote5_SD(Env.ZERO);
		rd.setNote5_VAT(Env.ZERO);

		rd.setNote6_Value(Env.ZERO);
		rd.setNote6_SD(Env.ZERO);
		rd.setNote6_VAT(Env.ZERO);

		rd.setNote7_Value(Env.ZERO);
		rd.setNote7_SD(Env.ZERO);
		rd.setNote7_VAT(Env.ZERO);

		rd.setNote8_Value(Env.ZERO);
		rd.setNote8_SD(Env.ZERO);
		rd.setNote8_VAT(Env.ZERO);

		rd.setNote9_Value(Env.ZERO);
		rd.setNote9_SD(Env.ZERO);
		rd.setNote9_VAT(Env.ZERO);

		// part 4
		rd.setNote10_Value(Env.ZERO);
		rd.setNote10_VAT(Env.ZERO);

		rd.setNote11_Value(Env.ZERO);
		rd.setNote11_VAT(Env.ZERO);

		rd.setNote12_Value(Env.ZERO);
		rd.setNote12_VAT(Env.ZERO);

		rd.setNote13_Value(Env.ZERO);
		rd.setNote13_VAT(Env.ZERO);

		rd.setNote14_Value(Env.ZERO);
		rd.setNote14_VAT(Env.ZERO);

		rd.setNote15_Value(Env.ZERO);
		rd.setNote15_VAT(Env.ZERO);

		rd.setNote16_Value(Env.ZERO);
		rd.setNote16_VAT(Env.ZERO);

		rd.setNote17_Value(Env.ZERO);
		rd.setNote17_VAT(Env.ZERO);

		rd.setNote18_Value(Env.ZERO);
		rd.setNote18_VAT(Env.ZERO);

		rd.setNote19_Value(Env.ZERO);
		rd.setNote19_VAT(Env.ZERO);

		rd.setNote20_Value(Env.ZERO);
		rd.setNote20_VAT(Env.ZERO);

		rd.setNote21_Value(Env.ZERO);
		rd.setNote21_VAT(Env.ZERO);

		rd.setNote22_Value(Env.ZERO);
		rd.setNote22_VAT(Env.ZERO);

		rd.setNote23_Value(Env.ZERO);
		rd.setNote23_VAT(Env.ZERO);

		rd.setNote24_VAT(Env.ZERO);
		rd.setNote25_VAT(Env.ZERO);
		rd.setNote26_VAT(Env.ZERO);
		rd.setNote27_VAT(Env.ZERO);
		rd.setNote28_VAT(Env.ZERO);
		rd.setNote29_VAT(Env.ZERO);
		rd.setNote30_VAT(Env.ZERO);
		rd.setNote31_VAT(Env.ZERO);
		rd.setNote32_VAT(Env.ZERO);
		rd.setNote33_VAT(Env.ZERO);

		rd.setNote34_Amount(Env.ZERO);
		rd.setNote35_Amount(Env.ZERO);
		rd.setNote36_Amount(Env.ZERO);
		rd.setNote37_Amount(Env.ZERO);
		rd.setNote38_Amount(Env.ZERO);
		rd.setNote39_Amount(Env.ZERO);
		rd.setNote40_Amount(Env.ZERO);
		rd.setNote41_Amount(Env.ZERO);
		rd.setNote42_Amount(Env.ZERO);
		rd.setNote43_Amount(Env.ZERO);
		rd.setNote44_Amount(Env.ZERO);
		rd.setNote45_Amount(Env.ZERO);
		rd.setNote46_Amount(Env.ZERO);
		rd.setNote47_Amount(Env.ZERO);
		rd.setNote48_Amount(Env.ZERO);
		rd.setNote49_Amount(Env.ZERO);
		rd.setNote50_Amount(Env.ZERO);
		rd.setNote51_Amount(Env.ZERO);
		rd.setNote52_Amount(Env.ZERO);
		rd.setNote53_Amount(Env.ZERO);
		rd.setNote54_Amount(Env.ZERO);
		rd.setNote55_Amount(Env.ZERO);
		rd.setNote56_Amount(Env.ZERO);
		rd.setNote57_Amount(Env.ZERO);
		rd.setNote58_Amount(Env.ZERO);
		rd.setNote59_Amount(Env.ZERO);
		rd.setNote60_Amount(Env.ZERO);
		rd.setNote61_Amount(Env.ZERO);
		rd.setNote62_Amount(Env.ZERO);
		rd.setNote63_Amount(Env.ZERO);
		rd.setNote64_Amount(Env.ZERO);
		rd.setNote65_Amount(Env.ZERO);
		rd.setNote66_Amount(Env.ZERO);
		rd.setNote67_Amount(Env.ZERO);
		rd.setNote68_Amount(Env.ZERO);

		// account code
		rd.setNote58_AccountCode("");
		rd.setNote59_AccountCode("");
		rd.setNote60_AccountCode("");
		rd.setNote61_AccountCode("");
		rd.setNote62_AccountCode("");
		rd.setNote63_AccountCode("");
		rd.setNote64_AccountCode("");

		//
		rd.setIsRefund(false);

		rd.setName("");
		rd.setDesignation("");
		rd.setPhone("");
		rd.setPOReference("");
		rd.setEMail("");
		
		if(!rd.save()) {
			throw new IllegalArgumentException ("Process Column not updated.");
		}

	}

	private String uName = "";
	private String uDesignation = "";
	private String uMbNo = "";
	private String uNID = "";
	private String uEmail = "";
	private void getUserInfo() {
		String sql = " select "
			+ " 		case when au.c_bpartner_ID > 0  "
			+ " 			then (select cb.name||'_'||coalesce (cb.name2,'')||'_'||coalesce (cb.taxID,'') from c_bpartner cb where cb.c_bpartner_ID = au.c_bpartner_ID) \n"
			+ " 			else au.name||'_'||'_' end uName "
			+ " 		, au.phone ,au.email  "
			+ " 	 from ad_user au "
			+ " 	 where au.isActive ='Y' "
			+ " 	 		and au.ad_user_id = (select ao.supervisor_id from ad_orginfo ao where ao.ad_org_ID = "+p_AD_Org_ID+" fetch first row only ) ";
		
		PreparedStatement pstmt = null;
		ResultSet rs = null;
		try {
			pstmt = DB.prepareStatement(sql, get_TrxName());
			rs = pstmt.executeQuery();
			while (rs.next()) {
				String[] d = rs.getString(1).split("_");
				
				if(d.length > 0) {
					uName = rs.getString(1).split("_")[0];
				}
				if(d.length > 1) {
					uDesignation = rs.getString(1).split("_")[1];
				}
				if(d.length > 2) {
					uNID = rs.getString(1).split("_")[2];
				}
				
				uMbNo = rs.getString(2);
				uEmail = rs.getString(3);
			}
		} // try
		catch (SQLException ex) {
			throw new DBException(ex);
		} finally {
			DB.close(rs, pstmt);
			rs = null;
			pstmt = null;
		}	
	}

	private BigDecimal note30_VAT = Env.ZERO;
	BigDecimal note9_value = Env.ZERO;
	BigDecimal note9_vatAmt = Env.ZERO;
	BigDecimal note9_sdAmt = Env.ZERO;

	BigDecimal note23_value = Env.ZERO;
	BigDecimal note23_vatAmt = Env.ZERO;

	// remaining picking data
	BigDecimal note54Amt = Env.ZERO;
	BigDecimal note55Amt = Env.ZERO;
	BigDecimal note56Amt = Env.ZERO;
	BigDecimal note57Amt = Env.ZERO;

	//
	private void setPartData() {

		//note30_VAT = Env.ZERO;
		note9_value = Env.ZERO;
		note9_vatAmt = Env.ZERO;
		note9_sdAmt = Env.ZERO;
		note23_value = Env.ZERO;
		note23_vatAmt = Env.ZERO;

		Timestamp dateSubmit = new Timestamp(System.currentTimeMillis());
		//
		X_T_ReturnFormData rd = new X_T_ReturnFormData(Env.getCtx(), T_ReturnFormData_ID, get_TrxName());
		rd.setAD_Org_ID(p_AD_Org_ID);

		if (bindata != null) {
			rd.setTaxID("" + bindata.get(0));
			rd.setTaxpayer("" + bindata.get(1));
			rd.setAddress("" + bindata.get(2));
			rd.setReference("" + bindata.get(3));
			rd.setEconomicActivity("" + bindata.get(4));
		}
		//
		rd.setC_Period_ID(p_C_Period_ID);
		rd.setReturnType("MR");
		// rd.setDateTrx(dateSubmit);
		//

		if (invoiceDataList.size() > 0) {
			for (int i = 0; i < invoiceDataList.size(); i++) {
				Vector noteLine = (Vector) invoiceDataList.get(i);
				int noteNo = (Integer) noteLine.get(0);
				BigDecimal value = (BigDecimal) noteLine.get(1);
				BigDecimal vatamt = (BigDecimal) noteLine.get(2);
				BigDecimal sdAmt = (BigDecimal) noteLine.get(3);

				// part 3
				if (noteNo == 1) {
					rd.setNote1_Value(value);
					rd.setNote1_VAT(vatamt);
					rd.setNote1_SD(sdAmt);
				}

				if (noteNo == 2) {
					rd.setNote2_Value(value);
					rd.setNote2_VAT(vatamt);
					rd.setNote2_SD(sdAmt);
				}

				if (noteNo == 3) {
					rd.setNote3_Value(value);
					rd.setNote3_VAT(vatamt);
					rd.setNote3_SD(sdAmt);
				}

				if (noteNo == 4) {
					rd.setNote4_Value(value);
					rd.setNote4_VAT(vatamt);
					rd.setNote4_SD(sdAmt);
				}

				if (noteNo == 5) {
					rd.setNote5_Value(value);
					rd.setNote5_VAT(vatamt);
					rd.setNote5_SD(sdAmt);
				}

				if (noteNo == 6) {
					rd.setNote6_Value(value);
					rd.setNote6_VAT(vatamt);
					rd.setNote6_SD(sdAmt);
				}

				if (noteNo == 7) {
					rd.setNote7_Value(value);
					rd.setNote7_VAT(vatamt);
					rd.setNote7_SD(sdAmt);
				}

				if (noteNo == 8) {
					rd.setNote8_Value(value);
					rd.setNote8_VAT(vatamt);
					rd.setNote8_SD(sdAmt);
				}

				if (noteNo >= 1 && noteNo <= 8) {
					note9_value = note9_value.add(value);
					note9_vatAmt = note9_vatAmt.add(vatamt);
					note9_sdAmt = note9_sdAmt.add(sdAmt);
				}

				// part 4
				if (noteNo == 10) {
					rd.setNote10_Value(value);
					rd.setNote10_VAT(vatamt);
				}

				if (noteNo == 11) {
					rd.setNote11_Value(value);
					rd.setNote11_VAT(vatamt);
				}

				if (noteNo == 12) {
					rd.setNote12_Value(value);
					rd.setNote12_VAT(vatamt);
				}

				if (noteNo == 13) {
					rd.setNote13_Value(value);
					rd.setNote13_VAT(vatamt);
				}

				if (noteNo == 14) {
					rd.setNote14_Value(value);
					rd.setNote14_VAT(vatamt);
				}

				if (noteNo == 15) {
					rd.setNote15_Value(value);
					rd.setNote15_VAT(vatamt);
				}

				if (noteNo == 16) {
					rd.setNote16_Value(value);
					rd.setNote16_VAT(vatamt);
				}

				if (noteNo == 17) {
					rd.setNote17_Value(value);
					rd.setNote17_VAT(vatamt);
				}

				if (noteNo == 18) {
					rd.setNote18_Value(value);
					rd.setNote18_VAT(vatamt);
				}

				if (noteNo == 19) {
					rd.setNote19_Value(value);
					rd.setNote19_VAT(vatamt);
				}

				if (noteNo == 20) {
					rd.setNote20_Value(value);
					rd.setNote20_VAT(vatamt);
				}

				if (noteNo == 21) {
					rd.setNote21_Value(value);
					vatamt  = Env.ZERO;
					rd.setNote21_VAT(vatamt);
				}

				if (noteNo == 22) {
					rd.setNote22_Value(value);
					vatamt  = Env.ZERO;
					rd.setNote22_VAT(vatamt);
				}

				if (noteNo >= 10 && noteNo <= 22) {
					note23_value = note23_value.add(value);
					note23_vatAmt = note23_vatAmt.add(vatamt);
				}

				// Issuance of Debit Note
				if (noteNo == 26) {
					rd.setNote26_VAT(vatamt);
				}

				// Issuance of Credit Note
				if (noteNo == 31) {
					rd.setNote31_VAT(vatamt);
				}
			}

			// note 9
			rd.setNote9_Value(note9_value);
			rd.setNote9_VAT(note9_vatAmt);
			rd.setNote9_SD(note9_sdAmt);

			// note 23
			rd.setNote23_Value(note23_value);
			rd.setNote23_VAT(note23_vatAmt);			
		}
		//

		rd.setNote30_VAT(note30_VAT);
		
		if (AdjustmentDataList.size() > 0) {
			for (int i = 0; i < AdjustmentDataList.size(); i++) {
				Vector noteLine = (Vector) AdjustmentDataList.get(i);
				int noteNo = (Integer) noteLine.get(0);
				BigDecimal value = (BigDecimal) noteLine.get(1);

				if (noteNo == 27) {
					rd.setNote27_VAT(value);
				}
				if (noteNo == 32) {
					rd.setNote32_VAT(value);
				}
				if (noteNo == 38) {
					rd.setNote38_Amount(value);
				}
				if (noteNo == 39) {
					rd.setNote39_Amount(value);
				}
				if (noteNo == 40) {
					rd.setNote40_Amount(value);
				}
				if (noteNo == 41) {
					rd.setNote41_Amount(value);
				}
				if (noteNo == 42) {
					rd.setNote42_Amount(value);
				}
				if (noteNo == 43) {
					rd.setNote43_Amount(value);
				}
				if (noteNo == 44) {
					rd.setNote44_Amount(value);
				}
				if (noteNo == 45) {
					rd.setNote45_Amount(value);
				}
				if (noteNo == 46) {
					rd.setNote46_Amount(value);
				}
				if (noteNo == 47) {
					rd.setNote47_Amount(value);
				}
				if (noteNo == 48) {
					rd.setNote48_Amount(value);
				}
				if (noteNo == 49) {
					rd.setNote49_Amount(value);
				}
				if (noteNo == 67) {
					rd.setNote50_Amount(value);
				}
				if (noteNo == 68) {
					rd.setNote51_Amount(value);
				}
			}
		}
		//
		getLastPeriodData();
		//
		if (VDSDataList.size() > 0) {
			for (int i = 0; i < VDSDataList.size(); i++) {
				Vector noteLine = (Vector) VDSDataList.get(i);
				int noteNo = (Integer) noteLine.get(0);
				BigDecimal value = (BigDecimal) noteLine.get(1);

				if (noteNo == 29) {
					rd.setNote29_VAT(value);
				}
			}
		}
		//
		accCodeThird = "";
		if (PaymentDataList.size() > 0) {
			for (int i = 0; i < PaymentDataList.size(); i++) {
				Vector noteLine = (Vector) PaymentDataList.get(i);
				int noteNo = (Integer) noteLine.get(0);
				BigDecimal value = (BigDecimal) noteLine.get(1);
				String accountcode = "" + noteLine.get(2);
				
				if(accountCodeMap.containsKey(""+noteNo)) {
					accCodeThird = ""+accountCodeMap.get(""+noteNo);
					accountcode = accCodeFirst+"/"+accCodeSecond+"/"+accCodeThird;
				}

				if (noteNo == 24) {
					rd.setNote24_VAT(value);
				}
				//
				if (noteNo == 58) {
					rd.setNote58_Amount(value);
					rd.setNote58_AccountCode(accountcode);
				}
				if (noteNo == 59) {
					rd.setNote59_Amount(value);
					rd.setNote59_AccountCode(accountcode);
				}
				if (noteNo == 60) {
					rd.setNote60_Amount(value);
					rd.setNote60_AccountCode(accountcode);
				}
				if (noteNo == 61) {
					rd.setNote61_Amount(value);
					rd.setNote61_AccountCode(accountcode);
				}
				if (noteNo == 62) {
					rd.setNote62_Amount(value);
					rd.setNote62_AccountCode(accountcode);
				}
				if (noteNo == 63) {
					rd.setNote63_Amount(value);
					rd.setNote63_AccountCode(accountcode);
				}
				if (noteNo == 64) {
					rd.setNote64_Amount(value);
					rd.setNote64_AccountCode(accountcode);
				}
				//
			}
		}

		if (note25Amt != null) {
			rd.setNote25_VAT(note25Amt);
		}
		
		//
		//if (!isAccCodeFound) {
			for (int i = 0; i < accCodeList.size(); i++) {
				Vector noteLine = (Vector) accCodeList.get(i);
				int noteNo = (Integer) noteLine.get(0);
				String accountcode = "" + noteLine.get(1);

				if (accountCodeMap.containsKey("" + noteNo)) {
					accCodeThird = "" + accountCodeMap.get("" + noteNo);
					accountcode = accCodeFirst + "/" + accCodeSecond + "/" + accCodeThird;
				}
				//
				if (noteNo == 58) {
					rd.setNote58_AccountCode(accountcode);
				}
				if (noteNo == 59) {
					rd.setNote59_AccountCode(accountcode);
				}
				if (noteNo == 60) {
					rd.setNote60_AccountCode(accountcode);
				}
				if (noteNo == 61) {
					rd.setNote61_AccountCode(accountcode);
				}
				if (noteNo == 62) {
					rd.setNote62_AccountCode(accountcode);
				}
				if (noteNo == 63) {
					rd.setNote63_AccountCode(accountcode);
				}
				if (noteNo == 64) {
					rd.setNote64_AccountCode(accountcode);
				}
			}
		//}
		//

		// part 5
		BigDecimal note28Amt = Env.ZERO;
		if (rd.getNote24_VAT() != null) {
			note28Amt = note28Amt.add(rd.getNote24_VAT());
		}
		if (rd.getNote25_VAT() != null) {
			note28Amt = note28Amt.add(rd.getNote25_VAT());
		}
		if (rd.getNote26_VAT() != null) {
			note28Amt = note28Amt.add(rd.getNote26_VAT());
		}
		if (rd.getNote27_VAT() != null) {
			note28Amt = note28Amt.add(rd.getNote27_VAT());
		}
		rd.setNote28_VAT(note28Amt);

		// part 6
		BigDecimal note33Amt = Env.ZERO;
		if (rd.getNote29_VAT() != null) {
			note33Amt = note33Amt.add(rd.getNote29_VAT());
		}
		if (note30_VAT != null) {
			note33Amt = note33Amt.add(note30_VAT);
		}
		if (rd.getNote31_VAT() != null) {
			note33Amt = note33Amt.add(rd.getNote31_VAT());
		}
		if (rd.getNote32_VAT() != null) {
			note33Amt = note33Amt.add(rd.getNote32_VAT());
		}
		rd.setNote33_VAT(note33Amt);

		// 34 Net Payable VAT for the Tax Period (Section- 45) ( 9C-23B+28-33)
		BigDecimal note34Amt = Env.ZERO;
		if (rd.getNote9_VAT() != null) {
			note34Amt = note34Amt.add(rd.getNote9_VAT());
		}
		if (note23_vatAmt != null) {
			note34Amt = note34Amt.subtract(note23_vatAmt);
		}
		if (note28Amt != null) {
			note34Amt = note34Amt.add(note28Amt);
		}
		if (note33Amt != null) {
			note34Amt = note34Amt.subtract(note33Amt);
		}
		rd.setNote34_Amount(note34Amt);

		// 52 Closing Balance of Last Tax Period (VAT)
		rd.setNote52_Amount(note52Amt);
		// 53 Closing Balance of Last Tax Period (SD)
		rd.setNote53_Amount(note53Amt);

		// 35 Net Payable VAT for the Tax Period after Adjustment with Closing Balance
		// and balance of form 18.6 [34-(52+56)]
		BigDecimal note35Amt = Env.ZERO;

		if (note34Amt != null) {
			note35Amt = note35Amt.add((BigDecimal) note34Amt);
		}
		if (note52Amt != null) {
			note35Amt = note35Amt.subtract(note52Amt);
		}

		if (note56Amt != null) {
			note35Amt = note35Amt.subtract(note56Amt);
		}
		rd.setNote35_Amount(note35Amt);

		// 36 Net Payable Supplementary Duty for the Tax Period (Before adjustment with
		// Closing Balance) [9B+38-(39+40)]
		BigDecimal note36Amt = Env.ZERO;
		if (note9_sdAmt != null) {
			note36Amt = note36Amt.add(note9_sdAmt);
		}
		if (rd.getNote38_Amount() != null) {
			note36Amt = note36Amt.add(rd.getNote38_Amount());
		}
		if (rd.getNote39_Amount() != null) {
			note36Amt = note36Amt.subtract((BigDecimal) rd.getNote39_Amount());
		}
		if (rd.getNote40_Amount() != null) {
			note36Amt = note36Amt.subtract((BigDecimal) rd.getNote40_Amount());
		}
		rd.setNote36_Amount(note36Amt);

		// 37 Net Payable Supplementary Duty for the Tax Period after Adjusted with
		// Closing Balance and balance of form 18.6 [36-(53+57)]
		BigDecimal note37Amt = Env.ZERO;
		if (note36Amt != null) {
			note37Amt = note37Amt.add(note36Amt);
		}
		if (note53Amt != null) {
			note37Amt = note37Amt.subtract(note53Amt);
		}
		if (note57Amt != null) {
			note37Amt = note37Amt.subtract(note57Amt);
		}
		rd.setNote37_Amount(note37Amt);

		// 50 Net payable VAT for treasury deposit ( 35+41+43+44)
		BigDecimal note50Amt = Env.ZERO;
		if (note35Amt != null) {
			note50Amt = note50Amt.add(note35Amt);
		}
		if (rd.getNote41_Amount() != null) {
			note50Amt = note50Amt.add(rd.getNote41_Amount());
		}
		if (rd.getNote43_Amount() != null) {
			note50Amt = note50Amt.add(rd.getNote43_Amount());
		}
		if (rd.getNote44_Amount() != null) {
			note50Amt = note50Amt.add(rd.getNote44_Amount());
		}
		rd.setNote50_Amount(note50Amt);

		// 51 Net payable SD for treasury deposit ( 37+42)
		BigDecimal note51Amt = Env.ZERO;
		if (note37Amt != null) {
			note51Amt = note51Amt.add(note37Amt);
		}
		if (rd.getNote42_Amount() != null) {
			note51Amt = note51Amt.add(rd.getNote42_Amount());
		}
		rd.setNote51_Amount(note51Amt);

		// 65 Closing Balance (VAT) [58 - (50 + 67) + The refund amount not approved]
		BigDecimal note65Amt = Env.ZERO;
		if (rd.getNote58_Amount() != null) {
			note65Amt = note65Amt.add(rd.getNote58_Amount());
		}
		if (rd.getNote50_Amount() != null) {
			note65Amt = note65Amt.subtract(rd.getNote50_Amount());
		}
		if (rd.getNote67_Amount() != null) {
			note65Amt = note65Amt.subtract(rd.getNote67_Amount());
		}
		// The refund amount not approved (remaining)

		rd.setNote65_Amount(note65Amt);

		// 66 Closing Balance (SD) [59 - (51 + 68) + The refund amount not approved]
		BigDecimal note66Amt = Env.ZERO;
		if (rd.getNote59_Amount() != null) {
			note66Amt = note66Amt.add(rd.getNote59_Amount());
		}
		if (note51Amt != null) {
			note66Amt = note66Amt.subtract(note51Amt);
		}
		if (rd.getNote68_Amount() != null) {
			note66Amt = note66Amt.subtract(rd.getNote68_Amount());
		}
		// The refund amount not approved (remaining)
		rd.setNote66_Amount(note66Amt);
		
		//
		rd.setName(uName);
		rd.setDesignation(uDesignation);
		rd.setPhone(uMbNo);
		rd.setEMail(uEmail);
		rd.setPOReference(uNID);
		//

		if (!rd.save()) {
			IsCommit = false;
			throw new IllegalArgumentException("T_ReturnFormData not saved.");
		} else {

		}

	}

	Vector bindata = new Vector();

	private void getBINData() {
		bindata.clear();

		String sql = " SELECT  "
				+ "		coalesce( (select ao2.taxid from ad_orginfo ao2 where (ao2.ad_org_ID = ao.ad_org_ID ) fetch first row only ),'') binNo "
				+ "    , coalesce(ao.name,'') taxpayer "
				+ "    , coalesce((select coalesce (cl.address1,'')||','|| coalesce (cl.city,'') || '-' || coalesce (cl.postal,'') from  ad_orginfo ao2  "
				+ "    	join c_location cl on (cl.c_location_ID = ao2.c_location_ID) where (ao2.ad_org_ID = ao.ad_org_ID )  "
				+ "    fetch first row only ),'') address"
				+ " , coalesce((select  bins.reference from T_BINSetup bins where bins.AD_Org_ID = ao.AD_Org_ID  fetch first row only ),'') Ownership "
				+ " , coalesce((select  bins.Description from T_BINSetup bins where bins.AD_Org_ID = ao.AD_Org_ID  fetch first row only ),'') Activity "
				+ " FROM  ad_org ao " + "WHERE " + "     ao.ad_org_ID = " + p_AD_Org_ID;

		PreparedStatement pstmt = null;
		ResultSet rs = null;
		try {
			pstmt = DB.prepareStatement(sql, get_TrxName());
			rs = pstmt.executeQuery();
			while (rs.next()) {
				bindata.add(rs.getString(1)); // 0 binNo
				bindata.add(rs.getString(2)); // 1 taxpayer
				bindata.add(rs.getString(3)); // 2 address
				bindata.add(rs.getString(4)); // 3 Ownership
				bindata.add(rs.getString(5));// 4 Activity
			}
		} // try
		catch (SQLException ex) {
			throw new DBException(ex);
		} finally {
			DB.close(rs, pstmt);
			rs = null;
			pstmt = null;
		}
	}

	private ArrayList invoiceDataList = new ArrayList();

	private void getInvoiceData() {
		invoiceDataList.clear();

		String extQ = "select coalesce (nomonths,0) from t_binsetup tb WHERE  tb.ad_org_ID = " + p_AD_Org_ID
				+ " and isactive ='Y' fetch first row only ";
		int noMonths = DB.getSQLValue(null, extQ);

		String sql = " SELECT "
				//+ "    ci2.noteno,  coalesce(sum(ci2.linenetamt), 0) linenetamt, coalesce(sum(ci2.taxamt), 0) vatamt "
				+ "    ci2.noteno"
				+ ", (case when ci2.noteno = 15 "
				+ "			then coalesce(sum(ci2.AssessableValue+ci2.CustomsDutyAmt+ci2.RegulatoryDutyAmt+ci2.SupplementaryDutyAmt), 0)"
				+ "   else coalesce(sum(ci2.linenetamt), 0) end) linenetamt"
				+ "		, (case when (ci2.noteno = 15 or ci2.noteno = 26) then coalesce(sum(ci2.vatamt), 0) else coalesce(sum(ci2.taxamt), 0) end ) vatamt "
				+ "    , coalesce(sum(ci2.supplementarydutyamt), 0) sdAmt "
				+ " , coalesce (sum(advancetaxamt), 0) advancetaxamt " + " FROM  c_invoice ci "
				+ "    JOIN c_invoiceline ci2 ON (ci2.c_invoice_ID = ci.c_invoice_id) " + "WHERE "
				+ "     ci2.ad_client_id = " + p_AD_Client_ID + "  and ci2.noteno > 0 "
				+ "    AND ci.docstatus IN ('CO', 'CL') "
				+ " and ci.ad_org_ID = "+p_AD_Org_ID 
				+ " and "
				+ " case when ci.issotrx ='N' then ci2.ITCDate::date between '"+ pr.getStartDate() + "'::date and '" + pr.getEndDate() + "'::date  "
						+ " else  ci.dateacct::date between '"+ pr.getStartDate() + "'::date and '" + pr.getEndDate() + "'::date"
				+ " end  "
				/*
				 * + "	 date_trunc('month', '" + pr.getStartDate() + "'::date-interval '" +
				 * noMonths + " months')::date " + " and '" + pr.getEndDate() + "'::date  "
				 */
				+ "GROUP BY   ci2.noteno, ci.ad_org_ID " 
				 + "order by	ci2.noteno ";

		PreparedStatement pstmt = null;
		ResultSet rs = null;
		try {
			pstmt = DB.prepareStatement(sql, get_TrxName());
			rs = pstmt.executeQuery();
			while (rs.next()) {
				Vector line = new Vector();
				line.add(rs.getInt(1)); // 0 noteno
				line.add(rs.getBigDecimal(2)); // 1 linenetamt
				line.add(rs.getBigDecimal(3)); // 2 vatamt
				line.add(rs.getBigDecimal(4)); // 3 sdAmt
				line.add(rs.getBigDecimal(5)); // 4 advancetaxamt
				invoiceDataList.add(line);
			}
		} // try
		catch (SQLException ex) {
			throw new DBException(ex);
		} finally {
			DB.close(rs, pstmt);
			rs = null;
			pstmt = null;
		}
	}

	private ArrayList AdjustmentDataList = new ArrayList();

	private void getAdjustmentData() {

		AdjustmentDataList.clear();

		String sql = "select  " + "	coalesce (tna2.noteno,0) noteno, sum(tna2.amount) amount " + "FROM "
				+ "    t_note_adjustment tna "
				+ "    JOIN t_note_adjustmentline tna2 ON (tna.t_note_adjustment_id = tna2.t_note_adjustment_id) "
				+ "WHERE " + "    tna.c_period_id = " + p_C_Period_ID
				+ " and tna.ad_org_ID = "+p_AD_Org_ID 
				+ " AND tna.isactive = 'Y' AND tna2.isactive = 'Y' " + "GROUP BY " + "    noteno " + "ORDER BY "
				+ "    noteno";

		PreparedStatement pstmt = null;
		ResultSet rs = null;
		try {
			pstmt = DB.prepareStatement(sql, get_TrxName());
			rs = pstmt.executeQuery();
			while (rs.next()) {
				Vector line = new Vector();
				line.add(rs.getInt(1)); // 0 noteno
				line.add(rs.getBigDecimal(2)); // 1 amount
				AdjustmentDataList.add(line);
			}
		} // try
		catch (SQLException ex) {
			throw new DBException(ex);
		} finally {
			DB.close(rs, pstmt);
			rs = null;
			pstmt = null;
		}
	}

	private ArrayList VDSDataList = new ArrayList();

	private void getVDSData() {

		VDSDataList.clear();

		String sql = "select coalesce (tv.noteno,0) noteno ,coalesce ( sum(tv.totalamt),0) totalamt\n"
				+ "from t_vds tv where coalesce (tv.noteno,0) > 0 " + " and tv.dateacct::date between '"
				+ pr.getStartDate() + "'::date and '" + pr.getEndDate() + "'::date "
				// + " and tv.processed ='Y' "
				+ " and tv.ad_org_ID = "+p_AD_Org_ID 
				+ " group by  coalesce (tv.noteno,0)  " + " ORDER BY  noteno";

		PreparedStatement pstmt = null;
		ResultSet rs = null;
		try {
			pstmt = DB.prepareStatement(sql, get_TrxName());
			rs = pstmt.executeQuery();
			while (rs.next()) {
				Vector line = new Vector();
				line.add(rs.getInt(1)); // 0 noteno
				line.add(rs.getBigDecimal(2)); // 1 amount
				VDSDataList.add(line);
			}
		} // try
		catch (SQLException ex) {
			throw new DBException(ex);
		} finally {
			DB.close(rs, pstmt);
			rs = null;
			pstmt = null;
		}

	}

	private ArrayList PaymentDataList = new ArrayList();
	private boolean isAccCodeFound = false;
	private ArrayList accCodeList = new ArrayList();
	private void getPaymentData() {

		PaymentDataList.clear();

		String sql = "select coalesce (tp.noteno,0), coalesce (sum(tp.payamt),0) payamt\n"
				+ ", string_agg((select ta.value||'_'||ta.name from t_accountcode ta where ta.t_accountcode_ID = tp.t_accountcode_ID  ),',') accountcode "
				+ " from t_paymentinovice tp  " + "where tp.processed ='Y' " + " and tp.dateacct::date between '"
				+ pr.getStartDate() + "'::date and '" + pr.getEndDate() + "'::date "
						+ " and tp.ad_org_ID = "+p_AD_Org_ID 
				+ " and coalesce (tp.noteno,0) > 0 " + " group by coalesce (tp.noteno,0) " + " ";

		PreparedStatement pstmt = null;
		ResultSet rs = null;
		try {
			pstmt = DB.prepareStatement(sql, get_TrxName());
			rs = pstmt.executeQuery();
			while (rs.next()) {
				Vector line = new Vector();
				line.add(rs.getInt(1)); // 0 noteno
				line.add(rs.getBigDecimal(2)); // 1 amount
				line.add(rs.getString(3)); // 2 accountcode
				PaymentDataList.add(line);
				
				if( rs.getInt(1) >= 58 && rs.getInt(1) <= 64) {
					if(rs.getString(3) != null && rs.getString(3).length() > 1 && isAccCodeFound == false) {
						isAccCodeFound = true;
					}
				}
			}
		} // try
		catch (SQLException ex) {
			throw new DBException(ex);
		} finally {
			DB.close(rs, pstmt);
			rs = null;
			pstmt = null;
		}

		// cash data
		sql = "select coalesce (sum(tp.payamt),0) payamt " + " from t_paymentinovice tp  "
				+ " where tp.processed ='Y' and  tp.tendertype ='X' " + "  and tp.dateacct::date between '"
				+ pr.getStartDate() + "'::date and '" + pr.getEndDate() + "'::date " + "";

		note25Amt = DB.getSQLValueBD(null, sql, new Object[] {});
		
		accCodeList.clear();
		//if (!isAccCodeFound) {
			sql = " select coalesce (noteno,0), ta.value||'_'||ta.name from t_accountcode ta where noteno > 0 ";

			pstmt = null;
			rs = null;
			try {
				pstmt = DB.prepareStatement(sql, get_TrxName());
				rs = pstmt.executeQuery();
				while (rs.next()) {
					Vector line = new Vector();
					line.add(rs.getInt(1)); // 0 noteno
					line.add(rs.getString(2)); // 1 accountcode
					accCodeList.add(line);
				}
			} // try
			catch (SQLException ex) {
				throw new DBException(ex);
			} finally {
				DB.close(rs, pstmt);
				rs = null;
				pstmt = null;
			}
		//}

	}

	private void getATData() {

		note30_VAT = Env.ZERO;

		String sql = " SELECT " + "    coalesce (sum(ci2.advancetaxamt), 0) advancetaxamt " + " FROM  c_invoice ci "
				+ "    JOIN c_invoiceline ci2 ON (ci2.c_invoice_ID = ci.c_invoice_id) " + "WHERE "
				+ "     ci2.ad_client_id = " + p_AD_Client_ID + "    AND ci.docstatus IN ('CO', 'CL') "
				+ " and ci.dateAcct::date between" + "	'" + pr.getStartDate() + "'::date and '" + pr.getEndDate()
				+ "'::date  "
				+ " and ci.ad_org_ID = "+p_AD_Org_ID 
				+ " and coalesce ((advancetaxamt), 0) > 0  " + " group by ci.dateAcct::date";

		PreparedStatement pstmt = null;
		ResultSet rs = null;
		try {
			pstmt = DB.prepareStatement(sql, get_TrxName());
			rs = pstmt.executeQuery();
			while (rs.next()) {
				note30_VAT = rs.getBigDecimal(1);
			}
		} // try
		catch (SQLException ex) {
			throw new DBException(ex);
		} finally {
			DB.close(rs, pstmt);
			rs = null;
			pstmt = null;
		}
	}

	BigDecimal note52Amt = Env.ZERO;
	BigDecimal note53Amt = Env.ZERO;
	BigDecimal note25Amt = Env.ZERO;

	private void getLastPeriodData() {

		note52Amt = Env.ZERO;
		note53Amt = Env.ZERO;

		// last period
		String sql = "  select coalesce(note52_amount,0) note52_amount, coalesce(note53_amount,0) note53_amount\n"
				+ "    from t_returnformdata tr  " + "    where tr.isactive='Y' "
				+ "    and tr.c_period_id  = (select coalesce(cp.c_period_id,0) from c_period cp where cp.ad_client_id=   "
				+ p_AD_Client_ID + "    	and ('" + pr.getStartDate()
				+ "'::date-5)::date between cp.startdate and cp.enddate )";

		PreparedStatement pstmt = null;
		ResultSet rs = null;
		try {
			pstmt = DB.prepareStatement(sql, get_TrxName());
			rs = pstmt.executeQuery();
			while (rs.next()) {
				note52Amt = rs.getBigDecimal(1);
				note53Amt = rs.getBigDecimal(2);
			}
		} // try
		catch (SQLException ex) {
			throw new DBException(ex);
		} finally {
			DB.close(rs, pstmt);
			rs = null;
			pstmt = null;
		}
	}

}
