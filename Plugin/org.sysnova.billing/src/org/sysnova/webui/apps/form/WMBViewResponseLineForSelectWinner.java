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
package org.sysnova.webui.apps.form;

import java.math.BigDecimal;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Savepoint;
import java.sql.Timestamp;
import java.text.DateFormat;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.Vector;
import java.util.logging.Level;

import org.adempiere.webui.apps.AEnv;
import org.adempiere.webui.component.Checkbox;
import org.adempiere.webui.component.ConfirmPanel;
import org.adempiere.webui.component.ListModelTable;
import org.adempiere.webui.component.ListboxFactory;
import org.adempiere.webui.component.Panel;
import org.adempiere.webui.component.WListbox;
import org.adempiere.webui.component.Window;
import org.adempiere.webui.event.WTableModelEvent;
import org.adempiere.webui.event.WTableModelListener;
import org.adempiere.webui.theme.ThemeManager;
import org.adempiere.webui.util.ZKUpdateUtil;
import org.adempiere.webui.window.FDialog;
import org.compiere.minigrid.ColumnInfo;
import org.compiere.minigrid.IDColumn;
import org.compiere.minigrid.IMiniTable;
import org.compiere.model.MAllocationHdr;
import org.compiere.model.MBPartner;
import org.compiere.model.MBPartnerLocation;
import org.compiere.model.MDocType;
import org.compiere.model.MLocation;
import org.compiere.model.MOrg;
import org.compiere.model.MPayment;
import org.compiere.model.MProduct;
import org.compiere.model.MRequisition;
import org.compiere.model.MRfQ;
import org.compiere.model.MRfQLine;
import org.compiere.model.MRfQResponse;
import org.compiere.model.MRfQResponseLine;
import org.compiere.model.MRfQResponseLineQty;
import org.compiere.model.MTable;
import org.compiere.model.MUser;
import org.compiere.util.CLogger;
import org.compiere.util.DB;
import org.compiere.util.Env;
import org.compiere.util.KeyNamePair;
import org.compiere.util.Msg;
import org.compiere.util.Trx;
import org.compiere.wf.MWFActivity;
import org.sysnova.model.MBillChecking;
import org.sysnova.model.MRfQResponseLineExt;
import org.zkoss.zk.ui.event.Event;
import org.zkoss.zk.ui.event.EventListener;
import org.zkoss.zk.ui.event.Events;
import org.zkoss.zul.Borderlayout;
import org.zkoss.zul.Center;
import org.zkoss.zul.North;
import org.zkoss.zul.South;
import org.zkoss.zul.Hbox;


/**
 *	Display Product Attribute Instance Info
 *
 *  @author     Jorg Janke
 *  @version    $Id: PAttributeInstance.java,v 1.3 2006/07/30 00:51:27 jjanke Exp $
 */
public class WMBViewResponseLineForSelectWinner extends Window implements EventListener<Event> ,WTableModelListener
{
	/**
	 * 
	 */
	private static final long serialVersionUID = -4052029122256207113L;

	/**
	 * 	Constructor
	 * 	@param title title
	 * 	@param M_Warehouse_ID warehouse key name pair
	 * 	@param M_Locator_ID locator
	 * 	@param M_Product_ID product key name pair
	 * 	@param C_BPartner_ID bp
	 */
	public WMBViewResponseLineForSelectWinner(int RFQ_ID, String title  )
	{
		super ();
		
		if(RFQ_ID > 0) {
			
			MRfQ rfq = new MRfQ(Env.getCtx(),RFQ_ID, null );
			title=title+"; RFQ: "+rfq.getDocumentNo();
		}
		
		this.setTitle( title);
		this.setBorder("normal");
		this.setSizable(true);
		this.setMaximizable(true);
		if (!ThemeManager.isUseCSSForWindowSize())
		{
			ZKUpdateUtil.setWindowWidthX(this, 1000);
			ZKUpdateUtil.setWindowHeightX(this, 550);
		}
		else
		{
			addCallback(AFTER_PAGE_ATTACHED, t-> {
				ZKUpdateUtil.setCSSHeight(this);
				ZKUpdateUtil.setCSSWidth(this);
			});
		}
		this.setSclass("pattribute-instance-dialog");
		
		init (RFQ_ID);
		AEnv.showCenterScreen(this);
	}	//	PAttributeInstance
	
	/**
	 * 	Initialization
	 *	@param M_Warehouse_ID wh
	 *	@param M_Locator_ID loc
	 *	@param M_Product_ID product
	 *	@param C_BPartner_ID partner
	 */
	private void init (int RFQ_ID)
	{
		log.info("RFQ_ID=" + RFQ_ID  );
		
		m_RFQ_ID = RFQ_ID;
		try
		{
			init();
			dynInit(RFQ_ID);
		}
		catch (Exception e)
		{
			log.log(Level.SEVERE, "", e);
		}
	}	// init	

	private Borderlayout mainLayout = new Borderlayout();
	private Panel northPanel = new Panel();
	private ConfirmPanel confirmPanel = new ConfirmPanel (true);
	private Checkbox showAll = new Checkbox();
	//
	//private WListbox 			m_table = new WListbox();
	private WListbox m_table = ListboxFactory.newDataTable();

	//	Parameter
	private int			 		m_M_Warehouse_ID;
	private int			 		m_M_Locator_ID;
	private int			 		m_M_Product_ID;
	private int			 		m_RFQ_ID;
	//
	private int					m_M_AttributeSetInstance_ID = -1;
	private String				m_M_AttributeSetInstanceName = null;
	private String				m_sql;
	/**	Logger			*/
	private static final CLogger log = CLogger.getCLogger(WMBViewResponseLineForSelectWinner.class);

	/**
	 * 	Static Init
	 * 	@throws Exception
	 */
	private void init() throws Exception
	{
		showAll.setLabel(Msg.getMsg(Env.getCtx(), "ShowAll"));
		
		this.appendChild(mainLayout);
		
		//	North
		Hbox box = new Hbox();
		box.setParent(northPanel);
		box.setPack("end");
		//box.appendChild(showAll);
		showAll.addEventListener(Events.ON_CHECK, this);
		
		North north = new North();
		north.setParent(mainLayout);
		north.appendChild(northPanel);
		
		//	Center
		Center center = new Center();
		center.setParent(mainLayout);
		ZKUpdateUtil.setHflex(m_table, "true");
		ZKUpdateUtil.setVflex(m_table, "true");
		center.appendChild(m_table);
		
		//	South
		South south = new South();
		south.setParent(mainLayout);
		south.appendChild(confirmPanel);
		confirmPanel.addActionListener(this);
		addEventListener(Events.ON_CANCEL, e -> onCancel());
	}	//	jbInit

	/**	Table Column Layout Info			*/
	private static ColumnInfo[] s_layout = new ColumnInfo[] 
	{
		new ColumnInfo(" ", "s.M_AttributeSetInstance_ID", IDColumn.class),
		new ColumnInfo(Msg.translate(Env.getCtx(), "Description"), "asi.Description", String.class),
		new ColumnInfo(Msg.translate(Env.getCtx(), "Lot"), "asi.Lot", String.class),
		new ColumnInfo(Msg.translate(Env.getCtx(), "SerNo"), "asi.SerNo", String.class), 
		new ColumnInfo(Msg.translate(Env.getCtx(), "GuaranteeDate"), "asi.GuaranteeDate", Timestamp.class),
		new ColumnInfo(Msg.translate(Env.getCtx(), "M_Locator_ID"), "l.Value", KeyNamePair.class, "s.M_Locator_ID"),
		new ColumnInfo(Msg.translate(Env.getCtx(), "QtyAvailable"), "SUM(s.QtyOnHand - s.QtyReserved)", Double.class),
		new ColumnInfo(Msg.translate(Env.getCtx(), "QtyOnHand"), "SUM(s.QtyOnHand)", Double.class),
		new ColumnInfo(Msg.translate(Env.getCtx(), "QtyReserved"), "SUM(s.QtyReserved)", Double.class),
		new ColumnInfo(Msg.translate(Env.getCtx(), "QtyOrdered"), "SUM(s.QtyOrdered)", Double.class),
		//	See RV_Storage
		new ColumnInfo(Msg.translate(Env.getCtx(), "GoodForDays"), "(daysbetween(asi.GuaranteeDate, getDate()))-p.GuaranteeDaysMin", Integer.class, true, true, null),
		new ColumnInfo(Msg.translate(Env.getCtx(), "ShelfLifeDays"), "daysbetween(asi.GuaranteeDate, getDate())", Integer.class),
		new ColumnInfo(Msg.translate(Env.getCtx(), "ShelfLifeRemainingPct"), "CASE WHEN p.GuaranteeDays > 0 THEN TRUNC(((daysbetween(asi.GuaranteeDate, getDate()))/p.GuaranteeDays)*100) ELSE 0 END", Integer.class),
	};
	/**	From Clause							*/
	private static String s_sqlFrom = "M_Storage s"
		+ " INNER JOIN M_Locator l ON (s.M_Locator_ID=l.M_Locator_ID)"
		+ " INNER JOIN M_Product p ON (s.M_Product_ID=p.M_Product_ID)"
		+ " LEFT OUTER JOIN M_AttributeSetInstance asi ON (s.M_AttributeSetInstance_ID=asi.M_AttributeSetInstance_ID)";
	/** Where Clause						*/
	private static String s_sqlWhere = "s.M_Product_ID=? AND l.M_Warehouse_ID=?"; 
	private static String s_sqlWhereWithoutWarehouse = " s.M_Product_ID=?"; 

	private String	m_sqlNonZero = " AND (s.QtyOnHand<>0 OR s.QtyReserved<>0 OR s.QtyOrdered<>0)";
	private String	m_sqlMinLife = "";

	/**
	 * 	Dynamic Init
	 * 	@param C_BPartner_ID BP
	 */
	private void dynInit(int rfq_ID)
	{
		if (log.isLoggable(Level.CONFIG)) log.config("RFQ_ID=" + rfq_ID);
		
		Vector<Vector<Object>> data = getPaymentData(rfq_ID);
		Vector<String> columnNames = getPaymentColumnNames();
		
		m_table.clear();
		
		//  Remove previous listeners
		m_table.getModel().removeTableModelListener(this);
		
		//  Set Model
		ListModelTable modelP = new ListModelTable(data);
		modelP.addTableModelListener(this);
		m_table.setData(modelP, columnNames);
		setPaymentColumnClass(m_table);
		
		m_table.addEventListener(Events.ON_SELECT, this);
		
		//============
		updateResponseLine();
		//========

	}	//	dynInit
	
	
	private void updateResponseLine() {
		int pRows = m_table.getRowCount();
		ArrayList<Integer> paymentList = new ArrayList<Integer>(pRows);
		
		BigDecimal paymentAppliedAmt = Env.ZERO;
		for (int i = 0; i < pRows; i++)
		{
			//if (((Boolean)m_table.getValueAt(i, 0)).booleanValue())
			//{										
				int loc = (Integer) m_table.getValueAt(i, 0);
				int resonseline_ID = (Integer)m_activity_List.get(loc-1);
				
				MRfQResponseLineExt line = new MRfQResponseLineExt(Env.getCtx(), resonseline_ID, null);
				//MRfQResponseLine line = new MRfQResponseLine(Env.getCtx(), resonseline_ID, null); 2025-11-05 added by shanzida

				if(line.isSelectedWinnerRecommend()) {
					m_table.setValueAt(true,i,8);
				}
				
			//}
		}
		
	}

	public void setPaymentColumnClass(IMiniTable paymentTable)
	{
		int i = 0;
		paymentTable.setColumnClass(i++, String.class, true);         //  0
		paymentTable.setColumnClass(i++, String.class, true);        //  1
		paymentTable.setColumnClass(i++, String.class, true);           //  2	
		paymentTable.setColumnClass(i++, String.class, true);       //  3
		paymentTable.setColumnClass(i++, String.class, true);       //  4
		paymentTable.setColumnClass(i++, String.class, true);      //  5
		paymentTable.setColumnClass(i++, String.class, true);      //  6
		paymentTable.setColumnClass(i++, String.class, true);      //  7		
		paymentTable.setColumnClass(i++, Boolean.class, false);         //  8-Selection
	}

	private ArrayList	m_activity_List = new ArrayList(); 
	private Vector<Vector<Object>> getPaymentData(int rfq_ID) {	
			m_activity_List.clear();

			int AD_User_ID=Env.getContextAsInt(Env.getCtx(), "#AD_User_ID");
			Vector<Vector<Object>> data = new Vector<Vector<Object>>();

			ArrayList filterData = new ArrayList();
			
			int sl=1;
			StringBuilder sql =new StringBuilder
					("select resl.c_rfqresponseline_id,reslq.c_rfqresponselineqty_id, res.c_rfqresponse_ID \n"
					   		+ "from c_rfqresponse res\n"
					   		+ "join c_rfqresponseline resl on(res.c_rfqresponse_id=resl.c_rfqresponse_id)\n"
					   		+ "join c_rfqresponselineqty reslq on(resl.c_rfqresponseline_id=reslq.c_rfqresponseline_id)\n"
					   		+ "where res.c_rfq_id="+rfq_ID+""
					   		+ " order by res.c_rfqresponse_ID "
					 );
			
			PreparedStatement pstmt = null;
			ResultSet rs = null;
			try
			{
				pstmt = DB.prepareStatement(sql.toString(), null);
				//pstmt.setInt (1, AD_User_ID);
				rs = pstmt.executeQuery();
				sl=1;
				
				while (rs.next())
				{
					Vector<Object> line = new Vector<Object>();					
					
					
					int c_rfqresponseline_id=rs.getInt(1);
					int c_rfqresponselineqty_id=rs.getInt(2);
					int c_rfqresponse_id = rs.getInt(3);
					
					MRfQResponse rfqres=new MRfQResponse(Env.getCtx(),c_rfqresponse_id, null);
					MBPartner bp = new MBPartner(Env.getCtx(),rfqres.getC_BPartner_ID(), null);
					String bplSql = "select c_bpartner_location_id from c_bpartner_location where c_bpartner_id="+bp.getC_BPartner_ID()+"";
					int bpl_loc_id=DB.getSQLValue(null,bplSql);
					MBPartnerLocation bpl = new MBPartnerLocation(Env.getCtx(),bpl_loc_id,null);
					MLocation loc = new MLocation(Env.getCtx(),bpl.getC_Location_ID(),null);
					System.out.println(bpl.getName());
				   
					MRfQResponseLine rfqresl=new MRfQResponseLine(Env.getCtx(),c_rfqresponseline_id, null);
					MRfQResponseLineQty rfqreslq=new MRfQResponseLineQty(Env.getCtx(),c_rfqresponselineqty_id, null);
					MRfQLine rfql=new MRfQLine(Env.getCtx(),rfqresl.getC_RfQLine_ID(), null);
					MProduct prod = new MProduct(Env.getCtx(),rfql.getM_Product_ID(),null);
					
					line.add(sl); // 0
					line.add(c_rfqresponseline_id); //1
					line.add(bp.getValue()); //2
					line.add(bp.getName()); //3
					//line.add(bpl.getName());//4
					line.add(prod.getValue()); //4
					line.add(prod.getName()); //5
					line.add(rfqreslq.getRanking()); //ranking //6
					line.add(rfqreslq.getPrice()); // 7
					line.add(Boolean.FALSE); //select winner //8
					line.add(c_rfqresponseline_id); //9
					line.add(c_rfqresponse_id); //10
					filterData.add(line);
					
					sl=sl+1;
				}
			}
			catch (SQLException e)
			{
				System.out.println(e.getMessage());
			}
			finally
			{
				DB.close(rs, pstmt);
			}
			
			data.clear();
			//==================filter data
			for (int i=0;i<filterData.size(); i++) {
				
				Vector line = (Vector) filterData.get(i);
				
				int response_ID = (Integer) line.get(10);
				int responseline_ID = (Integer) line.get(9);
				
				if(i+1 < filterData.size()) {
					
					Vector nline = (Vector) filterData.get(i+1);
					int nextresponse_ID = (Integer) nline.get(10);
					
					if(response_ID == nextresponse_ID) {
						//===========remove same rec
						if(i-1 < filterData.size() && i-1 > 0) {
							
							Vector pline = (Vector) filterData.get(i-1);
							int prevline_ID = (Integer) pline.get(10);

							if(prevline_ID == response_ID) {
								//line.set(1, "");
								//line.set(2, "");
								//line.set(3, "");
							}
							
						}
						data.add(line);
						
					}else {
						data.add(line);
					}
					
				}else {
					data.add(line);					
				}
				
				m_activity_List.add(responseline_ID);
			}					
			//end
			
			
			return data;
		
	}
	
	public Vector<String> getPaymentColumnNames()
	{	
		//  Header Info
		Vector<String> columnNames = new Vector<String>();
		
		columnNames.add("SL No");
		columnNames.add("Response ID");
		columnNames.add("BP Code");
		columnNames.add("Business Partner");
		//columnNames.add("Address");
		columnNames.add("Product Code");
		columnNames.add("Product Name");
		columnNames.add("Product Rank");
		columnNames.add("Price");
		columnNames.add("Recommend Winner");
		
		return columnNames;
	}

	/**
	 * 	Refresh Query
	 */
	private void refresh()
	{
		
	}	//	refresh

	public void onEvent(Event e) throws Exception 
	{
		if (e.getTarget().getId().equals("Ok"))
		{
			record_save();
		}
		else if (e.getTarget().getId().equals("Cancel"))
		{
			onCancel();
		}
		else if (e.getTarget() == showAll)
		{
			refresh();
		}
		else if (e.getTarget() == m_table)
		{
			//enableButtons();
		}
	}	//	actionPerformed

	Trx trx = null;
	private void record_save() {
		try
		{
			int AD_Client_ID=Env.getAD_Client_ID(Env.getCtx());
		//	MDocType doc=new MDocType(Env.getCtx(),C_DocType_ID,null);
			boolean IsReceipt = false;

			Savepoint sp1=null;
			Boolean isCommit=true;
			String info="";
			String paymentDocNo_str_All=""; 
			String trxName = Trx.createTrxName("WinnerSelection");	
			Trx localTrx = Trx.get(trxName, true);	
			localTrx.setDisplayName(getClass().getName()+"_onSave");
			try
			{
				int pRows = m_table.getRowCount();
				ArrayList<Integer> paymentList = new ArrayList<Integer>(pRows);
				
				BigDecimal paymentAppliedAmt = Env.ZERO;
				for (int i = 0; i < pRows && isCommit; i++)
				{
					if (((Boolean)m_table.getValueAt(i, 8)).booleanValue())
					{										
						int loc = (Integer) m_table.getValueAt(i, 0);
						int resonseline_ID = (Integer)m_activity_List.get(loc-1);
						
						if(isCommit ){
							//update winner response of supervisor
							//MRfQResponseLine line = new MRfQResponseLine(Env.getCtx(), resonseline_ID,  localTrx.getTrxName());
							MRfQResponseLineExt line = new MRfQResponseLineExt(Env.getCtx(), resonseline_ID,  localTrx.getTrxName());
							//2025-11-05 added shanzida
							line.setIsSelectedWinnerRecommend(true);
							if(!line.save()) {
								isCommit= false;
							}
							//
						}
						
					}
				}
				
				if (isCommit) 
				{
					localTrx.commit();
					detach();
				}
				else
				{
					localTrx.rollback();
					detach();
				}
				
			}catch(Exception ex)
			{
				try
					{
						///trx.getConnection().rollback(sp1);
						localTrx.rollback();
						detach();
					}
					catch(Exception e1)
					{
						//System.out.println("Excep111"+e1.getMessage());
					}				
			}
			finally 
			{
				localTrx.close();
			}			
		
		}
		catch (Exception e1) 
		{
			e1.printStackTrace();
			detach();		
		}
		finally{
				if(trx != null){
					trx.close();
					trx = null;
				}
		}		
	}

	private void onCancel() {
		m_M_AttributeSetInstance_ID = -1;
		m_M_AttributeSetInstanceName = null;
		detach();
	}
 
	/**
	 * 	Enable/Set Buttons and set ID
	 */
	private void enableButtons()
	{
		m_M_AttributeSetInstance_ID = -1;
		m_M_AttributeSetInstanceName = null;
		m_M_Locator_ID = 0;
		int row = m_table.getSelectedRow();
		boolean enabled = row != -1;
		if (enabled)
		{
			Integer ID = m_table.getSelectedRowKey();
			if (ID != null)
			{
				m_M_AttributeSetInstance_ID = ID.intValue();
				m_M_AttributeSetInstanceName = (String)m_table.getValueAt(row, 1);
				//
				Object oo = m_table.getValueAt(row, 5);
				if (oo instanceof KeyNamePair)
				{
					KeyNamePair pp = (KeyNamePair)oo;
					m_M_Locator_ID = pp.getKey();
				}
			}
		}
		confirmPanel.getButton("Ok").setEnabled(enabled);
		if (log.isLoggable(Level.FINE)) log.fine("M_AttributeSetInstance_ID=" + m_M_AttributeSetInstance_ID 
			+ " - " + m_M_AttributeSetInstanceName
			+ "; M_Locator_ID=" + m_M_Locator_ID);
	}	//	enableButtons

	//TODO: double click support for WListbox
	/**
	 *  Mouse Clicked
	 *  @param e event
	 */
	/*
	public void mouseClicked(MouseEvent e)
	{
		//  Double click with selected row => exit
		if (e.getClickCount() > 1 && m_table.getSelectedRow() != -1)
		{
			enableButtons();
			dispose();
		}
	}*/   //  mouseClicked


	/**
	 * 	Get Attribute Set Instance
	 *	@return M_AttributeSetInstance_ID or -1
	 */
	public int getM_AttributeSetInstance_ID()
	{
		return m_M_AttributeSetInstance_ID;
	}	//	getM_AttributeSetInstance_ID

	/**
	 * 	Get Instance Name
	 * 	@return Instance Name
	 */
	public String getM_AttributeSetInstanceName()
	{
		return m_M_AttributeSetInstanceName;
	}	//	getM_AttributeSetInstanceName

	/**
	 * 	Get Locator
	 *	@return M_Locator_ID or 0
	 */
	public int getM_Locator_ID()
	{
		return m_M_Locator_ID;
	}	//	getM_Locator_ID

	@Override
	public void tableChanged(WTableModelEvent event) {
		// TODO Auto-generated method stub
		
	}

}	//	PAttributeInstance