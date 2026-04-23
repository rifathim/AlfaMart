package org.sysnova.model;

import java.sql.ResultSet;
import java.util.List;
import java.util.Properties;

import org.compiere.model.Query;

public class MIOC extends X_T_IOC {

	private static final long serialVersionUID = 1L;

	public MIOC(Properties ctx, int T_IOC_ID, String trxName) {
		super(ctx, T_IOC_ID, trxName);
		// TODO Auto-generated constructor stub
	}

	public MIOC(Properties ctx, ResultSet rs, String trxName) {
		super(ctx, rs, trxName);
		// TODO Auto-generated constructor stub
	}

	/** Lines */
	protected MIOCLine[] m_lines = null;

	/**
	 * Get Lines
	 * 
	 * @param requery true to requery from DB
	 * @return array of lines
	 */
	public MIOCLine[] getLines(boolean requery) {
		if (m_lines != null && !requery) {
			set_TrxName(m_lines, get_TrxName());
			return m_lines;
		}
		//
		List<MIOCLine> list = new Query(getCtx(), I_T_IOCLine.Table_Name, "T_IOC_ID = ?", get_TrxName())
				.setParameters(get_ID()).setOrderBy(MIOCLine.COLUMNNAME_T_IOCLine_ID).list();
		m_lines = list.toArray(new MIOCLine[list.size()]);
		return m_lines;
	} // getLines

	/**
	 * Get Lines
	 * 
	 * @param requery true to requery from DB
	 * @return array of lines
	 */
	public MIOCLine[] getconsumptionLines() {

		//
		List<MIOCLine> list = new Query(getCtx(), I_T_IOCLine.Table_Name, "T_IOC_ID = ? and ioclinetype ='C' ",
				get_TrxName()).setParameters(get_ID()).setOrderBy(MIOCLine.COLUMNNAME_T_IOCLine_ID).list();
		m_lines = list.toArray(new MIOCLine[list.size()]);
		return m_lines;
	} // getLines

}
