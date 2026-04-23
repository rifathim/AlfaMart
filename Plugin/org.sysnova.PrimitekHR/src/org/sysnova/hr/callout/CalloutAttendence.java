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
package org.sysnova.hr.callout;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.util.Calendar;
import java.util.Date;
import java.util.Properties;
import java.util.logging.Level;

import org.adempiere.base.IColumnCallout;
import org.compiere.model.CalloutEngine;
import org.compiere.model.GridField;
import org.compiere.model.GridTab;
import org.compiere.model.MProduct;
import org.compiere.model.MTab;
import org.compiere.util.CLogger;
import org.compiere.util.DB;
import org.compiere.util.DisplayType;
import org.compiere.util.Env;
import org.sysnova.hr.model.MHREmployee;
import org.sysnova.hr.model.X_HR_Experience;
import org.sysnova.hr.model.X_T_HR_HolidayLine;
import org.sysnova.hr.model.X_T_HR_Shift;
import java.time.LocalDate;
import java.time.Period;

/**
 * HR Employee
 *
 * @author Ayesha
 */
public class CalloutAttendence implements IColumnCallout {

	CLogger log = CLogger.getCLogger(CalloutAttendence.class);

	@Override
	public String start(Properties ctx, int WindowNo, GridTab mTab, GridField mField, Object value, Object oldValue) {

		int ad_tab_ID = mField.getAD_Tab_ID();
		MTab tab = new MTab(Env.getCtx(), ad_tab_ID, null);
		String tableName = tab.getAD_Table().getTableName();
		String columnName = mField.getColumnName();

		if (tableName.equalsIgnoreCase(X_T_HR_Shift.Table_Name)) {
			if (columnName.equalsIgnoreCase(X_T_HR_Shift.COLUMNNAME_StartTime)
					|| columnName.equalsIgnoreCase(X_T_HR_Shift.COLUMNNAME_EndTime)

			) {
				updateShiftDuration(ctx, WindowNo, mTab, mField, oldValue);
			}
			if (columnName.equalsIgnoreCase(X_T_HR_Shift.COLUMNNAME_WaitTime)
					|| columnName.equalsIgnoreCase(X_T_HR_Shift.COLUMNNAME_EndWaitTime)) {
				updateBreakDuration(ctx, WindowNo, mTab, mField, oldValue);
			}
		}
		
		if (tableName.equalsIgnoreCase(X_T_HR_HolidayLine.Table_Name)) {
			if (columnName.equalsIgnoreCase(X_T_HR_HolidayLine.COLUMNNAME_DateFrom)
					|| columnName.equalsIgnoreCase(X_T_HR_HolidayLine.COLUMNNAME_DateTo)

			) {
				holidayDuration(ctx, WindowNo, mTab, mField, oldValue);
			}
		}

		//

		return null;
	}

	private String updateBreakDuration(Properties ctx, int windowNo, GridTab mTab, GridField mField, Object oldValue) {

		Timestamp StartDate = (Timestamp) mTab.getValue("WaitTime");
		Timestamp EndDate = (Timestamp) mTab.getValue("EndWaitTime");
		if (StartDate != null && EndDate != null) {
			// Milliseconds difference
			long millisDiff = EndDate.getTime() - StartDate.getTime();
			// Convert milliseconds to BigDecimal
			BigDecimal millis = new BigDecimal(millisDiff);
			// 1 hour = 1000 ms * 60 sec * 60 min
			BigDecimal millisInHour = new BigDecimal(1000 * 60 * 60);
			// Get difference in hours (with decimal)
			BigDecimal hours = millis.divide(millisInHour, 1, BigDecimal.ROUND_HALF_UP);

			if (hours != null) {
				mTab.setValue("DurationReal", hours);
			}
		}

		return null;
	}

	private String updateShiftDuration(Properties ctx, int WindowNo, GridTab mTab, GridField mField, Object value) {

		Timestamp StartDate = (Timestamp) mTab.getValue("StartTime");
		Timestamp EndDate = (Timestamp) mTab.getValue("EndTime");
		if (StartDate != null && EndDate != null) {

			// Milliseconds difference
			long millisDiff = EndDate.getTime() - StartDate.getTime();
			// Convert milliseconds to BigDecimal
			BigDecimal millis = new BigDecimal(millisDiff);
			// 1 hour = 1000 ms * 60 sec * 60 min
			BigDecimal millisInHour = new BigDecimal(1000 * 60 * 60);
			// Get difference in hours (with decimal)
			BigDecimal hours = millis.divide(millisInHour, 1, BigDecimal.ROUND_HALF_UP);

			if (hours != null) {
				mTab.setValue("Duration", hours);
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
	public String updateProbation(Properties ctx, int WindowNo, GridTab mTab, GridField mField, Object value) {
		Timestamp StartDate = (Timestamp) mTab.getValue("StartDate");
		BigDecimal day = (BigDecimal) mTab.getValue("MonthDay");

		if (StartDate != null && day != null) {
			Date StartDate_d = new Date(StartDate.getTime());
			int day_i = day.intValue();
			Calendar calendar = Calendar.getInstance();
			calendar.setTime(StartDate_d);
			calendar.add(Calendar.DATE, day_i);
			Date confirmDate = calendar.getTime();
			Timestamp confirmDate_ts = new Timestamp(confirmDate.getTime());

			if (confirmDate_ts.before(StartDate)) {
				if (mField.getColumnName().equals(MHREmployee.COLUMNNAME_StartDate)) {
					mTab.setValue("StartDate", null);
				}
				if (mField.getColumnName().equals(MHREmployee.COLUMNNAME_MonthDay)) {
					mTab.setValue("MonthDay", null);
				}
				return "DateInconsistent";
			}

			mTab.setValue("ConfirmDate", confirmDate_ts);

		} else
			return "";

		return "";
	} // product
	
	/**
	 * @author shyamal@sysnova.com: on 10-08-2025
	 * holiday
	 */
	private String holidayDuration(Properties ctx, int WindowNo, GridTab mTab, GridField mField, Object value) {

		Timestamp StartDate = (Timestamp) mTab.getValue("DateFrom");
		Timestamp EndDate = (Timestamp) mTab.getValue("DateTo");
		if (StartDate != null && EndDate != null) {

			// Milliseconds difference
			long millisDiff = EndDate.getTime() - StartDate.getTime();
			// Convert milliseconds to BigDecimal
			BigDecimal millis = new BigDecimal(millisDiff);
			// 1 hour = 1000 ms * 60 sec * 60 min
			BigDecimal millisInDay = new BigDecimal(1000 * 60 * 60 * 24);
			// Get difference in hours (with decimal)
			BigDecimal days = millis.divide(millisInDay, 1, BigDecimal.ROUND_HALF_UP);

			if (days != null) {
				mTab.setValue("Qty", days.add(new BigDecimal(1)));
			}
		}
		return null;
	}

} // CalloutInOut
