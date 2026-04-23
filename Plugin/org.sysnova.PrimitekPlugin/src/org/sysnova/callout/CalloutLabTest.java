/******************************************************************************
 * Product: Adempiere ERP & CRM Smart Business Solution                        *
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

import java.sql.*;
import java.util.*;
import java.util.logging.*;

import org.adempiere.base.IColumnCallout;
import org.compiere.model.CalloutEngine;
import org.compiere.model.GridField;
import org.compiere.model.GridTab;
import org.compiere.model.MTab;
import org.compiere.util.*;
import org.sysnova.model.MInLine;
import org.sysnova.model.MReceiving;
import org.sysnova.model.MSampleRegistration;
import org.sysnova.model.MlabTestLine;

/**
 * Request Callouts
 * 
 * @author Jorg Janke
 * @version $Id: CalloutRequest.java,v 1.2 2006/07/30 00:51:05 jjanke Exp $
 */
public class CalloutLabTest implements IColumnCallout {

	CLogger log = CLogger.getCLogger(CalloutLabTest.class);

	@Override
	public String start(Properties ctx, int WindowNo, GridTab mTab, GridField mField, Object value, Object oldValue) {

		int ad_tab_ID = mField.getAD_Tab_ID();
		MTab tab = new MTab(Env.getCtx(), ad_tab_ID, null);
		String tableName = tab.getAD_Table().getTableName();
		String columnName = mField.getColumnName();

		if (tableName.equalsIgnoreCase(MlabTestLine.Table_Name)
				&& ((columnName.equalsIgnoreCase(MlabTestLine.COLUMNNAME_LT_Test_Property_ID)))) {
			if (mField.getValue() != null) {
				if (value != null) {
					return testPropertyType(ctx, WindowNo, mTab, mField, value);
				}
			}
		}

		return null;
	}

	public String testPropertyType(Properties ctx, int WindowNo, GridTab mTab, GridField mField, Object value) {
		String colName = mField.getColumnName();
		log.info(colName + "=" + value);
		if (value == null)
			return "";

		Integer LT_Test_Property_ID = (Integer) value;
		String sql = "Select LT_Test_Property_type from LT_Test_Property where  LT_Test_Property_ID=?";
		try {
			PreparedStatement pstmt = DB.prepareStatement(sql, null);
			pstmt.setInt(1, LT_Test_Property_ID.intValue());
			ResultSet rs = pstmt.executeQuery();
			if (rs.next()) {
				String type = rs.getString(1);
				mTab.setValue("LT_Test_Property_type", type);
			}
			rs.close();
			pstmt.close();
		} catch (SQLException e) {
			log.log(Level.SEVERE, sql, e);
		}
		return "";
	}

} // CalloutRequest
