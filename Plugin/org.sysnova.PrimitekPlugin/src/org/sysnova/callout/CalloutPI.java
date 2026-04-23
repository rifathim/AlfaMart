/******************************************************************************
 * Product: Adempiere ERP & CRM Smart Business Solution                       *
 * Copyright (C) 1999-2006 ComPiere, Inc. All Rights Reserved.                *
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
 * ComPiere, Inc., 2620 Augustine Dr. #245, Santa Clara, CA 95054, USA        *
 * or via info@compiere.org or http://www.compiere.org/license.html           *
 *****************************************************************************/
package org.sysnova.callout;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.Properties;
import java.util.logging.Level;

import org.adempiere.base.IColumnCallout;
import org.compiere.model.CalloutEngine;
import org.compiere.model.GridField;
import org.compiere.model.GridTab;
import org.compiere.model.MProduct;
import org.compiere.util.CLogger;
import org.compiere.util.DB;
import org.compiere.util.DisplayType;
import org.compiere.util.Env;
import org.sysnova.model.MProformaInvoiceLine;

/**
 * Proforma Invoice
 *
 * @author Ayesha
 */
public class CalloutPI implements IColumnCallout {

	CLogger log = CLogger.getCLogger(CalloutPI.class);

	@Override
	public String start(Properties ctx, int WindowNo, GridTab mTab, GridField mField, Object value, Object oldValue) {

		if (mField.getColumnName().equals(MProformaInvoiceLine.COLUMNNAME_M_Product_ID)) {
			if (mField.getValue() != null) {
				if (value != null) {
					return product(ctx, WindowNo, mTab, mField, value);
				}
			}
		}
		if (mField.getColumnName().equals(MProformaInvoiceLine.COLUMNNAME_Price)
				|| mField.getColumnName().equals(MProformaInvoiceLine.COLUMNNAME_QtyOrdered)) {
			if (mField.getValue() != null) {
				if (value != null) {
					return totamt(ctx, WindowNo, mTab, mField, value);
				}
			}
		}

		return null;
	}

	/**
	 * T_ProformaInvoiceLine - Default UOM/Description for Product.
	 * 
	 * @param ctx      context
	 * @param WindowNo window no
	 * @param mTab     tab model
	 * @param mField   field model
	 * @param value    new value
	 * @return error message or ""
	 */
	public String product(Properties ctx, int WindowNo, GridTab mTab, GridField mField, Object value) {

		Integer M_Product_ID = (Integer) value;
		if (M_Product_ID == null || M_Product_ID.intValue() == 0)
			return "";

		// Set UOM
		MProduct product = MProduct.get(ctx, M_Product_ID.intValue());
		mTab.setValue("C_UOM_ID", Integer.valueOf(product.getC_UOM_ID()));
		// Set Description
		mTab.setValue("Description", product.getDescription());

		return "";
	} // product

	/**
	 * T_ProformaInvoiceLine - Default UOM/Description for Product.
	 * 
	 * @param ctx      context
	 * @param WindowNo window no
	 * @param mTab     tab model
	 * @param mField   field model
	 * @param value    new value
	 * @return error message or ""
	 */
	public String totamt(Properties ctx, int WindowNo, GridTab mTab, GridField mField, Object value) {

		BigDecimal Price = (BigDecimal) mTab.getValue("Price");
		BigDecimal Qty = (BigDecimal) mTab.getValue("QtyOrdered");

		BigDecimal totalAmt = Price.multiply(Qty).setScale(2, BigDecimal.ROUND_HALF_UP);
		if (totalAmt == null)
			totalAmt = Env.ZERO;

		mTab.setValue("TotalAmt", totalAmt);

		return "";
	} // product

} // CalloutInOut