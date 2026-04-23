package org.sysnova.general.model;

import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.text.SimpleDateFormat;
import java.util.Properties;

import org.adempiere.exceptions.DBException;
import org.compiere.model.MBPGroup;
import org.compiere.model.MBPartner;
import org.compiere.util.DB;
import org.compiere.util.Msg;

public class MBPartnerExt extends MBPartner {

	public MBPartnerExt(Properties ctx, int C_BPartner_ID, String trxName) {
		super(ctx, C_BPartner_ID, trxName);
	}

	public MBPartnerExt(Properties ctx, ResultSet rs, String trxName) {
		super(ctx, rs, trxName);
	}

	//
	public static final String COLUMNNAME_JoiningDate = "JoiningDate";
	public void setJoiningDate(Timestamp JoiningDate) {
		set_Value(COLUMNNAME_JoiningDate, JoiningDate);
	}
	public Timestamp getJoiningDate() {
		return (Timestamp) get_Value(COLUMNNAME_JoiningDate);
	}
	
	//
	@Override
	protected boolean beforeSave(boolean newRecord) {
		super.beforeSave(newRecord);

		// 07 dec 2024ayesha@ID autimation for Employee from Joining Date@
		System.out.println("getValue() " + getValue());
		if (newRecord) {
			if (isEmployee()) {

				if (getJoiningDate() == null) {
					log.saveError("Error", "Please provide Joining Date");
					return false;
				}

				if (getValue() != null) {
					// already exists
				} else {

					boolean isSaved = updateEmployeeID();
					if (!isSaved) {
						log.saveError("Error", errMessage);
						return false;
					}
				}
			}
		}
		// end
		return true;
	} // beforeSave

	//ayesha@ID autimation for Employee from Joining Date@
  	String errMessage = "";
	private boolean updateEmployeeID() {
		try {
			String empID = "";
			SimpleDateFormat formatter11 = new SimpleDateFormat("yyMM");
			String date_s = formatter11.format(getJoiningDate());

			int existingVal = 0;

			String sql = "select max(substring(cb.value,5)::int) from c_bpartner cb where cb.isEmployee ='Y' and cb.value like '"
					+ date_s + "%' ";

			PreparedStatement pstmt = null;
			ResultSet rs = null;
			try {
				pstmt = DB.prepareStatement(sql, get_TrxName());
				rs = pstmt.executeQuery();
				while (rs.next()) {
					existingVal = rs.getInt(1);
				}
			} // try
			catch (SQLException ex) {
				throw new DBException(ex);
			} finally {
				DB.close(rs, pstmt);
				rs = null;
				pstmt = null;
			}

			int next_sl = existingVal + 1;			
			String next_slNo_str = "001";
			if (existingVal > 0) {
				next_slNo_str = "" + next_sl;
			}

			String pre_zero = "";
			for (int i = 0; i < (3 - next_slNo_str.length()); i++) {
				pre_zero = "0" + pre_zero;
			}

			empID = date_s + pre_zero + next_slNo_str;
			setValue(empID);
		} catch (Exception e) {
			return false;
		}
		return true;
	}
	//

}
