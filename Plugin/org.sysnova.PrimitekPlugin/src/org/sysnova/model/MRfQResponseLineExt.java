package org.sysnova.model;

import java.sql.ResultSet;
import java.sql.Timestamp;
import java.util.Properties;

import org.compiere.model.MRfQLine;
import org.compiere.model.MRfQResponse;
import org.compiere.model.MRfQResponseLine;

public class MRfQResponseLineExt extends MRfQResponseLine{

	private static final long serialVersionUID = 1L;
	public MRfQResponseLineExt(Properties ctx, int C_RfQResponseLine_ID, String trxName) {
		super(ctx, C_RfQResponseLine_ID, trxName);
		// TODO Auto-generated constructor stub
	}
	public MRfQResponseLineExt(MRfQResponse response, MRfQLine line) {
		super(response, line);
		// TODO Auto-generated constructor stub
	}
	public MRfQResponseLineExt(Properties ctx, ResultSet rs, String trxName) {
		super(ctx, rs, trxName);
		// TODO Auto-generated constructor stub
	}

	//
	
    public static final String COLUMNNAME_IsSelectedWinnerRecommend = "IsSelectedWinnerRecommend";

	/** Set Selected Winner Recommend.
		@param IsSelectedWinnerRecommend The response is the selected winner
	*/
	public void setIsSelectedWinnerRecommend (boolean IsSelectedWinnerRecommend)
	{
		set_Value (COLUMNNAME_IsSelectedWinnerRecommend, Boolean.valueOf(IsSelectedWinnerRecommend));
	}

	/** Get Selected Winner Recommend.
		@return The response is the selected winner
	  */
	public boolean isSelectedWinnerRecommend()
	{
		Object oo = get_Value(COLUMNNAME_IsSelectedWinnerRecommend);
		if (oo != null) 
		{
			 if (oo instanceof Boolean) 
				 return ((Boolean)oo).booleanValue(); 
			return "Y".equals(oo);
		}
		return false;
	}

	public static final String COLUMNNAME_ValidTo = "ValidTo";
	public void setValidTo (Timestamp ValidTo)
	{
		set_Value (COLUMNNAME_ValidTo, ValidTo);
	}
	public Timestamp getValidTo()
	{
		return (Timestamp)get_Value(COLUMNNAME_ValidTo);
	}
	

}
