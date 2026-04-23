package org.sysnova.process;

import java.math.BigDecimal;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

import org.adempiere.exceptions.AdempiereException;
import org.compiere.model.Query;
import org.sysnova.model.X_M_ProductionBatch;
import org.sysnova.model.X_M_ProductionBatchLine;
import org.compiere.process.ProcessInfoParameter;
import org.compiere.process.SvrProcess;
import org.compiere.util.AdempiereUserError;
import org.compiere.util.DB;
import org.compiere.util.Env;

/**
 * 
 * Process to create production lines based on the plans
 * defined for a particular production header
 * @author Shyamal on 06-07-2022
 *
 */
@org.adempiere.base.annotation.Process
public class ProductionCreateBatch extends SvrProcess {

	private int p_M_ProductionBatch_ID=0;
	private X_M_ProductionBatch m_productionbatch = null;
	
	
	protected void prepare() {
		
		ProcessInfoParameter[] para = getParameter();
		p_M_ProductionBatch_ID = getRecord_ID();
		m_productionbatch = new X_M_ProductionBatch(getCtx(), p_M_ProductionBatch_ID, get_TrxName());

	}	//prepare

	@Override
	protected String doIt() throws Exception {

		if ( m_productionbatch.get_ID() == 0 )
			throw new AdempiereUserError("Could not load production Batch header");
		return createLines();

	}
	
	protected String createLines() throws Exception {
		
		int created = 0;
			Query planQueryExist = new Query(getCtx(), X_M_ProductionBatchLine.Table_Name, "M_ProductionBatchLine.M_ProductionBatch_ID=?", get_TrxName());
			List<X_M_ProductionBatchLine> plans1 = planQueryExist.setParameters(m_productionbatch.getM_ProductionBatch_ID()).list();
			if(plans1.size()>0)
			{
				return "Already Exist Production Batch Palns";
			}
			ArrayList bom_list=getBomList();
			int lineno=10;
			int pplanid=0;
			X_M_ProductionBatchLine pp = new X_M_ProductionBatchLine(getCtx(), 0 , get_TrxName());
			pp.setM_ProductionBatch_ID(m_productionbatch.get_ID());
			pp.setM_Product_ID(m_productionbatch.getM_Product_ID());
			pp.setM_Locator_ID(m_productionbatch.getM_Locator_ID());
			pp.setQtyOrdered(m_productionbatch.getTargetQty());
			pp.setProductionQty(Env.ZERO);
			pp.setLine(lineno);
			pp.save();
			pplanid=pp.get_ID();
			lineno=pp.getLine();
			
			for(int i=0;i<bom_list.size();i++)
			{
				lineno=lineno+10;
				ArrayList bomlist=(ArrayList) bom_list.get(i);
				int bom_id=(Integer)bomlist.get(0);
				int bom_productid=(Integer)bomlist.get(1);
				BigDecimal bomqty=(BigDecimal)bomlist.get(2);
				
				X_M_ProductionBatchLine prev_pp = new X_M_ProductionBatchLine(getCtx(), pplanid , get_TrxName());
				X_M_ProductionBatchLine current_pp = new X_M_ProductionBatchLine(getCtx(), 0 , get_TrxName());
				
				current_pp.setM_ProductionBatch_ID(m_productionbatch.get_ID());
				current_pp.setM_Product_ID(bom_productid);
				current_pp.setM_Locator_ID(m_productionbatch.getM_Locator_ID());
				current_pp.setQtyOrdered(bomqty.multiply(prev_pp.getQtyOrdered()));
				current_pp.setProductionQty(Env.ZERO);
				current_pp.setLine(lineno);
				current_pp.save();
				pplanid=current_pp.get_ID();
				
			}
		return "OK";
	}

	private ArrayList getBomList()
	{
		ArrayList main_bomProduct_list=new ArrayList();
		ArrayList bomProduct_list=null;
		String sql = "select pp_product_bom_id,bom_product_id,qtybom from (WITH RECURSIVE included_productbom(m_product_id,pp_product_bom_id,bom_product_id,qtybom,isbom) AS (select p.m_product_id,pb.pp_product_bom_id,pbl.m_product_id as bom_product_id,pbl.qtybom,pp.isbom \r\n"
				+ "from \r\n"
				+ "m_product p \r\n"
				+ "join pp_product_bom pb on(p.m_product_id = pb.m_product_id) \r\n"
				+ "join pp_product_bomline pbl on(pb.pp_product_bom_id = pbl.pp_product_bom_id) \r\n"
				+ "join m_product pp on(pbl.m_product_id = pp.m_product_id) \r\n"
				+ "where  p.ad_client_id="+Env.getAD_Client_ID(getCtx())+" and p.m_product_id="+m_productionbatch.getM_Product_ID()+"\r\n"
				+ "UNION ALL select p.m_product_id,pb.pp_product_bom_id,pbl.m_product_id as bom_product_id, pbl.qtybom,pp.isbom \r\n"
				+ "from included_productbom p \r\n"
				+ "join pp_product_bom pb on(p.bom_product_id = pb.m_product_id) \r\n"
				+ "join pp_product_bomline pbl on(pb.pp_product_bom_id = pbl.pp_product_bom_id) \r\n"
				+ "join m_product pp on(pbl.m_product_id = pp.m_product_id) )\r\n"
				+ "select m_product_id, pp_product_bom_id,bom_product_id,qtybom,isbom \r\n"
				+ "from included_productbom rec where isbom = 'Y' \r\n"
				+ "order by m_product_id) as p";
		
		PreparedStatement pstmt = null;
		ResultSet rs = null;
		try
		{
			pstmt = DB.prepareStatement(sql, get_TrxName());
			rs = pstmt.executeQuery();
			while (rs.next())
			{
				bomProduct_list=new ArrayList();
				
				int bom_id=rs.getInt(1);
				int bom_product_id=rs.getInt(2);
				BigDecimal qtybom=rs.getBigDecimal(3);
				bomProduct_list.add(bom_id);
				bomProduct_list.add(bom_product_id);
				bomProduct_list.add(qtybom);
				
				main_bomProduct_list.add(bomProduct_list);
			}
		}
		catch (SQLException ex)
		{
			throw new AdempiereException("Unable to load production lines", ex);
		}
		finally
		{
			DB.close(rs, pstmt);
			rs = null;
			pstmt = null;
		}
		return main_bomProduct_list;
	}
}
