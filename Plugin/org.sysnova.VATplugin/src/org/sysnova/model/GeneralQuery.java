package org.sysnova.model;

import java.math.BigDecimal;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Timestamp;

import org.adempiere.exceptions.DBException;
import org.compiere.model.MProduct;
import org.compiere.util.DB;
import org.compiere.util.Env;

public class GeneralQuery {
	
	public BigDecimal getIOCPrice(int M_Product_ID, Timestamp DateTrx) {
		BigDecimal price = Env.ZERO;

		String sql = " select coalesce(ti.totalamt) from t_ioc ti  "
				+ " where ti.m_product_id  = "+M_Product_ID
				+ " and ti.validfrom <= '"+DateTrx+"'::date and ti.isactive ='Y' "
				+ " and ti.DateTrx is not null  "
				+ " order by ti.validfrom desc "
				+ " fetch first row only ";

		PreparedStatement pstmt = null;
		ResultSet rs = null;
		try {
			pstmt = DB.prepareStatement(sql, null);
			rs = pstmt.executeQuery();
			while (rs.next()) {
				price = rs.getBigDecimal(1);				
			}
		} // try
		catch (SQLException ex) {
			throw new DBException(ex);
		} finally {
			DB.close(rs, pstmt);
			rs = null;
			pstmt = null;
		}		
		return price;
	}
	
	public boolean getIOCConf(int AD_Org_ID) {
		boolean isIOC = false;

		String sql = "  Select IsIOCRate from T_BINSetup where isactive ='Y' and AD_Org_ID = "+AD_Org_ID;

		PreparedStatement pstmt = null;
		ResultSet rs = null;
		try {
			pstmt = DB.prepareStatement(sql, null);
			rs = pstmt.executeQuery();
			while (rs.next()) {
				isIOC = rs.getBoolean(1);				
			}
		} // try
		catch (SQLException ex) {
			throw new DBException(ex);
		} finally {
			DB.close(rs, pstmt);
			rs = null;
			pstmt = null;
		}		
		return isIOC;
	}
	
	public BigDecimal getProductVAT(MProductExt product) {
		BigDecimal vatRate = Env.ZERO;

		if (!product.isIsExemption()) {
			if (product.getValueAddedTax() != null) {
				vatRate = (BigDecimal) product.getValueAddedTax();
			} else {
				String sql = " Select coalesce(ValueAddedTax,0)  from T_HSCodeRate where isactive ='Y' and T_HSCode_ID = "
						+ product.getCustomsTariffNumber_ID();
				vatRate = DB.getSQLValueBD(null, sql, new Object[] {});
				if (vatRate == null)
					vatRate = Env.ZERO;
			}
		}
		
		return vatRate;
	}
}
