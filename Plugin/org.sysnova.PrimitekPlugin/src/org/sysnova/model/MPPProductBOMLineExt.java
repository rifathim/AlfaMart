package org.sysnova.model;

import java.sql.ResultSet;
import java.util.List;
import java.util.Properties;

import org.compiere.model.Query;
import org.eevolution.model.I_PP_Product_BOMLine;
import org.eevolution.model.MPPProductBOM;
import org.eevolution.model.MPPProductBOMLine;

public class MPPProductBOMLineExt extends MPPProductBOMLine {

	private static final long serialVersionUID = 1L;

	public MPPProductBOMLineExt(Properties ctx, int PP_Product_BOMLine, String trxName)
	{
		super(ctx, PP_Product_BOMLine, trxName);
	} //	MPPProductBOMLine
	
	public MPPProductBOMLineExt(Properties ctx, ResultSet rs, String trxName) {
		super(ctx, rs, trxName);
		// TODO Auto-generated constructor stub
	}

	public static MPPProductBOMLine[] getBOMLines(MPPProductBOM bom) {
		// TODO Auto-generated method stub
		return getBOMLines(bom.getCtx(), bom.getPP_Product_BOM_ID(), bom.get_TrxName());
	}

	public static MPPProductBOMLine[] getBOMLines(Properties ctx, int PP_Product_BOM_ID, String trxName) {
		// TODO Auto-generated method stub
				final String whereClause = "PP_Product_BOM_ID=?";
				List <MPPProductBOMLine> list = new Query(ctx, I_PP_Product_BOMLine.Table_Name, whereClause, trxName)
				.setParameters(PP_Product_BOM_ID)
				.setOrderBy("Line")
				.list();
		 
				MPPProductBOMLine[] retValue = new MPPProductBOMLine[list.size()];
				list.toArray(retValue);
				return retValue;
	}
}
