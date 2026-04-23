package org.sysnova.callout;

import java.math.BigDecimal;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.Properties;

import org.adempiere.base.IColumnCallout;
import org.adempiere.exceptions.DBException;
import org.compiere.model.GridField;
import org.compiere.model.GridTab;
import org.compiere.model.MProductCategory;
import org.compiere.model.X_C_Invoice;
import org.compiere.util.CLogger;
import org.compiere.util.DB;
import org.compiere.util.Env;
import org.sysnova.model.MProductExt;

public class CallOutProductExt implements IColumnCallout {

	CLogger log = CLogger.getCLogger(CallOutProductExt.class);

	@Override
	public String start(Properties ctx, int WindowNo, GridTab mTab, GridField mField, Object value, Object oldValue) {

		if (mField.getColumnName().equals(MProductExt.COLUMNNAME_M_Product_Category_ID)) { //   "M_Product_Category_ID")) {
			if (value != null) {
				updateProductSoldPurchase(ctx, WindowNo, mTab, mField, value);
			}
		}
		if (mField.getColumnName().equals( MProductExt.COLUMNNAME_CustomsTariffNumber_ID)) {// HS/Service code selection CustomsTariffNumber_ID
			if (value != null) {
				updateProductVATdata(ctx, WindowNo, mTab, mField, value);
			}
		}
		return null;
	}

	private void updateProductSoldPurchase(Properties ctx, int windowNo, GridTab mTab, GridField mField, Object value) {

		if (value != null) {

			mTab.setValue("IsPurchased", false);
			mTab.setValue("IsSold", false);
			Integer M_Product_Category_ID = (Integer) mTab.getValue("M_Product_Category_ID");
			if (M_Product_Category_ID > 0) {
				MProductCategory pc = new MProductCategory(Env.getCtx(), M_Product_Category_ID, null);
				String cat_name = pc.getName().toLowerCase();
				if (cat_name.contains("raw materials") || cat_name.contains("packaging materials")
						|| cat_name.contains("general consumables") 
						|| cat_name.contains("service") || cat_name.contains("asset")) {
					mTab.setValue("IsPurchased", true);
				}

				if (cat_name.contains("finished goods")) {
					mTab.setValue("IsSold", true);
				}
				
				if (cat_name.contains("service")) {
					mTab.setValue("ProductType", "S");	
					clearVATdata(mTab);
				}
				if (cat_name.contains("asset")) {
					mTab.setValue("ProductType", "A");	
					clearVATdata(mTab);
				}
			}
		}
	}

	private void updateProductVATdata(Properties ctx, int windowNo, GridTab mTab, GridField mField, Object value) {

		clearVATdata(mTab);

		if (value != null) {
			int T_HSCode_ID = (Integer) value;
			BigDecimal CustomsDuty = Env.ZERO;
			BigDecimal SupplementaryDuty = Env.ZERO;
			BigDecimal ValueAddedTax = Env.ZERO;
			BigDecimal AdvanceIncomeTax = Env.ZERO;
			BigDecimal RegulatoryDuty = Env.ZERO;
			BigDecimal AdvanceTax = Env.ZERO;
			BigDecimal TotalTaxIncidence = Env.ZERO;
			boolean IsTariff = false;
			boolean IsVDS = false;

			String sql = " Select CustomsDuty,SupplementaryDuty, ValueAddedTax,AdvanceIncomeTax, RegulatoryDuty"
					+ " , AdvanceTax , TotalTaxIncidence,IsTariff,IsVDS  from T_HSCodeRate "
					+ " where isactive ='Y' and T_HSCode_ID = " + T_HSCode_ID
					+ " and validfrom<= CURRENT_DATE order by validfrom ";

			PreparedStatement pstmt = null;
			ResultSet rs = null;
			try {
				pstmt = DB.prepareStatement(sql, null);
				rs = pstmt.executeQuery();
				while (rs.next()) {
					CustomsDuty = rs.getBigDecimal(1);
					SupplementaryDuty = rs.getBigDecimal(2);
					ValueAddedTax = rs.getBigDecimal(3);
					AdvanceIncomeTax = rs.getBigDecimal(4);
					RegulatoryDuty = rs.getBigDecimal(5);
					AdvanceTax = rs.getBigDecimal(6);
					TotalTaxIncidence = rs.getBigDecimal(7);
					IsTariff = rs.getBoolean(8);
					IsVDS = rs.getBoolean(9);
				}
			} // try
			catch (SQLException ex) {
				throw new DBException(ex);
			} finally {
				DB.close(rs, pstmt);
				rs = null;
				pstmt = null;
			}

			mTab.setValue("CustomsDuty", CustomsDuty);
			mTab.setValue("SupplementaryDuty", SupplementaryDuty);
			mTab.setValue("ValueAddedTax", ValueAddedTax);
			mTab.setValue("AdvanceIncomeTax", AdvanceIncomeTax);
			mTab.setValue("RegulatoryDuty", RegulatoryDuty);
			mTab.setValue("AdvanceTax", AdvanceTax);
			mTab.setValue("TotalTaxIncidence", TotalTaxIncidence);
			mTab.setValue("IsTariff", IsTariff);
			mTab.setValue("IsVDS", IsVDS);
		}
	}

	private void clearVATdata(GridTab mTab) {
		mTab.setValue("CustomsDuty", Env.ZERO);
		mTab.setValue("SupplementaryDuty", Env.ZERO);
		mTab.setValue("ValueAddedTax", Env.ZERO);
		mTab.setValue("AdvanceIncomeTax", Env.ZERO);
		mTab.setValue("RegulatoryDuty", Env.ZERO);
		mTab.setValue("AdvanceTax", Env.ZERO);
		mTab.setValue("TotalTaxIncidence", Env.ZERO);
		mTab.setValue("IsTariff", false);
		mTab.setValue("IsVDS", false);
	}
}
