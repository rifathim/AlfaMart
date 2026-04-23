package org.sysnova.general.model;

import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

import org.compiere.model.MColumn;
import org.compiere.util.DB;
import org.compiere.util.Env;

public class GeneralQueryCode {

	public int getColumnID(String tableName, String ColumnName) {
		int column_ID = MColumn.getColumn_ID(tableName, ColumnName);
		return column_ID;
	}

	public int getReference(String referenceName) {

		int rec_ID = 0;

		String sql = " select AD_reference_ID from AD_reference where name ='" + referenceName + "' ";

		PreparedStatement pstmt = null;
		ResultSet rs = null;

		pstmt = DB.prepareStatement(sql.toString(), null);
		try {
			rs = pstmt.executeQuery();
			while (rs.next()) {
				rec_ID = rs.getInt(1);
			}
			rs.close();
			pstmt.close();
		} catch (SQLException e) {
			e.printStackTrace();
		}
		return rec_ID;	
	}
	//
	protected String		m_processMsg = null;
 	public String getProcessMsg() {
		return m_processMsg;
	}

}
