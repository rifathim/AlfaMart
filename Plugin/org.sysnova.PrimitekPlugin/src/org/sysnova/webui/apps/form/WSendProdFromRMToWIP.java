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

/**
* Susmita
*/

package org.sysnova.webui.apps.form;

import java.math.BigDecimal;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.text.DecimalFormat;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Enumeration;
import java.util.HashMap;
import java.util.Iterator;
import java.util.Map;
import java.util.Properties;
import java.util.Set;
import java.util.StringTokenizer;
import java.util.Vector;
import java.util.logging.Level;

import org.adempiere.exceptions.DBException;
import org.adempiere.report.jasper.ReportStarter;
import org.adempiere.util.Callback;
import org.adempiere.webui.component.Button;
import org.adempiere.webui.component.Checkbox;
import org.adempiere.webui.component.ConfirmPanel;
import org.adempiere.webui.component.Grid;
import org.adempiere.webui.component.GridFactory;
import org.adempiere.webui.component.Label;
import org.adempiere.webui.component.ListItem;
import org.adempiere.webui.component.Listbox;
import org.adempiere.webui.component.Panel;
import org.adempiere.webui.component.Row;
import org.adempiere.webui.component.Rows;
import org.adempiere.webui.component.Textbox;
import org.adempiere.webui.component.VerticalBox;
import org.adempiere.webui.editor.WDateEditor;
import org.adempiere.webui.editor.WEditor;
import org.adempiere.webui.editor.WNumberEditor;
import org.adempiere.webui.editor.WPAttributeEditor;
import org.adempiere.webui.editor.WSearchEditor;
import org.adempiere.webui.editor.WTableDirEditor;
import org.adempiere.webui.event.ValueChangeListener;
import org.adempiere.webui.event.DialogEvents;
import org.adempiere.webui.event.ValueChangeEvent;
import org.adempiere.webui.panel.ADForm;
import org.adempiere.webui.panel.CustomForm;
import org.adempiere.webui.panel.IFormController;
import org.adempiere.webui.process.WProcessInfo;
import org.adempiere.webui.session.SessionManager;
import org.adempiere.webui.theme.ThemeManager;
import org.adempiere.webui.util.ZKUpdateUtil;
import org.adempiere.webui.window.FDialog;
import org.compiere.model.GridField;
import org.compiere.model.GridTab;
import org.compiere.model.MAttributeInstance;
import org.compiere.model.MAttributeSet;
import org.compiere.model.MAttributeSetInstance;
import org.compiere.model.MClient;
import org.compiere.model.MDocType;
import org.compiere.model.MLocator;
import org.compiere.model.MLookup;
import org.compiere.model.MLookupFactory;
import org.compiere.model.MMailText;
import org.compiere.model.MMovement;
import org.compiere.model.MMovementLine;
import org.compiere.model.MOrder;
import org.compiere.model.MOrderLine;
import org.compiere.model.MOrg;
import org.compiere.model.MPInstance;
import org.compiere.model.MPInstancePara;
import org.compiere.model.MPeriod;
import org.compiere.model.MProduct;
import org.compiere.model.MRequisitionLine;
import org.compiere.model.MRole;
import org.compiere.model.MUOM;
import org.compiere.model.MUser;
import org.compiere.model.MWarehouse;
import org.compiere.model.PO;
import org.sysnova.model.X_T_Requisition;
import org.sysnova.model.X_T_RequisitionLine;
import org.compiere.process.ProcessInfo;
import org.compiere.util.CLogger;
import org.compiere.util.DB;
import org.compiere.util.DisplayType;
import org.compiere.util.Env;
import org.compiere.util.KeyNamePair;
import org.compiere.util.Msg;
import org.compiere.util.Trx;
import org.zkoss.zk.ui.event.Event;
import org.zkoss.zk.ui.event.EventListener;
import org.zkoss.zk.ui.event.Events;
import org.zkoss.zk.ui.util.Clients;
import org.zkoss.zul.Caption;
import org.zkoss.zul.Groupbox;
import org.zkoss.zul.Radio;
import org.zkoss.zul.Radiogroup;


public class WSendProdFromRMToWIP extends CustomViewFormFactory implements IFormController, EventListener , ValueChangeListener 
{
	private static final long serialVersionUID = 1L;
	/**	Optional Transaction		*/
	private String			m_trxName = null;

	/**	Product to create BOMs from	*/
	private MProduct m_product;
	
	/** BOM Qty						*/
	private BigDecimal m_qty = Env.ONE;
	
	/**	Logger			*/
	private static CLogger log = CLogger.getCLogger(WSendProdFromRMToWIP.class);
	
	/**	List of all selectors		*/
	private ArrayList m_selectionList = new ArrayList();
	private ArrayList moveLineLabelList = new ArrayList();
	HashMap ll =new HashMap();

	private ArrayList numberBox = new ArrayList();
	private ArrayList LeftQtyBox = new ArrayList();
	private ArrayList DocNoBox = new ArrayList();
	/**	List of all quantities		*/
	private ArrayList<Textbox> m_qtyList = new ArrayList<Textbox>();
	ArrayList attributeset =new ArrayList();
	/**	List of all products		*/
	private ArrayList<Integer> m_productList = new ArrayList<Integer>();
	
	/** Alternative Group Lists		*/
	private HashMap<String, Radiogroup> m_buttonGroups = new HashMap<String,Radiogroup>();

	private ConfirmPanel confirmPanel = new ConfirmPanel(true);
	private VerticalBox selectionPanel = new VerticalBox();
	
	private Label orgLabel = new Label();
	private WTableDirEditor orgField;
	//private Label orgField = new Label();
	private Label locatorLabel = new Label();
	private Label wareHouseLabel = new Label();
	
	private Groupbox grpSelectionPanel = new Groupbox();
	private Groupbox grpSelectProd = new Groupbox();
	
	////////////////////////////////////////////////////////////////////////
	/** MTab pointer            */
	private GridTab m_mTab = null;
	/** Other parameters   */
	Trx trx = null;
	///////////////////////////////////////////////////////////////////////////////
	Properties ctx = Env.getCtx();
	String trxName="RMCONF"; // 18 Nov 09
	MAttributeInstance mAttributeInstance=null;
	int M_AttributeSetInstance_ID=0;
	/**	List of all m_attributesetInsList		*/
	private ArrayList<WPAttributeEditor>	m_attributesetInsList = new ArrayList<WPAttributeEditor>();
	WPAttributeEditor productAttribute=null;
	GridField m_gridField=null;
    //////////////////////////////////////////////
	private int AD_Org_ID=0;
	private int M_Locator_ID=0;
	private int productCategory_ID=0;
	private int locatorTo_ID=0;
	
	/**	Line Counter				*/
	private int			m_productLine = 0;
	private ArrayList<String> m_attributesetInsFromList = new ArrayList<String>();
	/**	List of Availavle Qty quantities		*/
	private ArrayList<String> m_AvlQtyList = new ArrayList<String>();
	private ArrayList	m_locatorList = new ArrayList();
	private ArrayList rcvProdList_Qty = new ArrayList();

	
	
	/**	List of Mov Qty quantities		*/
	private ArrayList<Textbox>		m_MovQtyList = new ArrayList<Textbox>();
	private String info="";
	
	private Listbox wareHouseField = new Listbox();

	ArrayList productList =new ArrayList();
	
	//Grid productLayout = GridFactory.newGridLayout();
	Grid productLayout = new Grid();
	Rows productRows = productLayout.newRows();
	
	Row productRow=null;
	Row productColRow=null;
	
	Panel parameterPanel = new Panel();
	Panel productListPanel = new Panel();
	int ad_warehouse_id=0;
	
	private Label dateLabel = new Label();
	private WDateEditor dateField = new WDateEditor();

	int statusID=0; //17 june 09
	boolean isSave=false; //12 July 09
	boolean isEntered=false; // 29 July 09
	//String versionNo="v 2.0 2010/06/16"; //16 Jun 10 05.30 PM
	String versionNo="v 2.1 2010/12/23"; // 23 Dec 10 05.25 PM
	int T_Requisition_ID=0; // 01 Sep 09
	//private Listbox locatorField1 = new Listbox();//08 Nov 09
	private Label moveWarehouseLabel = new Label();
	private Listbox moveWarehouseField = new Listbox();

	
	Grid summaryLayout = GridFactory.newGridLayout(); 
	Rows summaryRows = summaryLayout.newRows();
	Row summaryRow=null; 
	private HashMap summaryMap=new HashMap();
	int orgID=0; //11 Aug 09
	
	private Listbox productField = new Listbox();//
	private ArrayList productField_ID_List=new ArrayList();
	Label productLabel=new Label("Product:");
	int old_productCategory_ID=0;
	private Textbox description = new Textbox();
	DecimalFormat df = new DecimalFormat();
	int AD_User_ID = 0;
	//int m_locatorfrom_id = 0;
	private Listbox locatorField = new Listbox();
	int ad_warehouseFrom_id=0;
	int transit_WH_ID = 0;
	
	private Label sentDocNoLabel = new Label("Sent Doc No for selection");
	private Textbox sentDocNoField = new Textbox();
	
	private Label prodPlanLabel = new Label("Production Batch");
	private Listbox prodPlanField =  new Listbox();
	int M_ProductionBatch_id = 0;
	
	private Label reqNoLabel = new Label("Requisition No");
	private Listbox reqNoField = new Listbox();

	/////////////////////////////////////////////////////////////
	private Button voidbtn = new Button("Close Requisition");
	//////////////////////////////////////////////////////
	private int print_rec_ID =0;
	
	
	private CustomForm form = new CustomForm();
	int m_WindowNo=form.getWindowNo();
	public ADForm getForm() {
	return form;
	}

	
	public WSendProdFromRMToWIP()
	{
		log.info("");
		Env.setContext(Env.getCtx(), m_WindowNo, "", "");
		try
		{
			 confirmPanel = new ConfirmPanel(true);
			 dynParameter();
			//	Top Selection Panel
			 //17 June 09
			 int StatusID =getStatusID();
			 System.out.println("StatusID::"+StatusID);
			 /*if(StatusID==0)
			 {
				 String sms="Don't Login with * Organization"; 
				FDialog.warn(m_WindowNo,sms, "Error");
				return ;
				 
			 }*/
			 //else{
				 createSelectionPanel();
				 createMainPanel();
			 //}

			//	Center
			
			confirmPanel.addActionListener(Events.ON_CLICK, this);
		}
		catch(Exception e)
		{
			log.log(Level.SEVERE, "", e);
		}
	}	//	init

	/**
	 * 	Dispose
	 */
	public void dispose()
	{
		if (selectionPanel != null)
			selectionPanel.getChildren().clear();
		
		if (m_selectionList != null)
			m_selectionList.clear();
		
		if (m_productList != null)
			m_productList.clear();
		
		if (m_qtyList != null)
			m_qtyList.clear();
		
		if (m_buttonGroups != null)
			m_buttonGroups.clear();
		
		if (grpSelectProd != null)
			grpSelectProd.getChildren().clear();
	}	//	dispose
	
	/**
	 *  Initialize Parameter fields
	 *  @throws Exception if Lookups cannot be initialized
	 */
	
	private void dynParameter() throws Exception
	{
		Properties ctx = Env.getCtx();
		//  Date set to Login Date
		dateField.setValue(Env.getContextAsDate(Env.getCtx(), "#Date"));
				
		MLookup orgL = MLookupFactory.get (Env.getCtx(), m_WindowNo, 0, 3660, DisplayType.TableDir);
		orgField = new WTableDirEditor ("AD_Org_ID", false, false, true, orgL);
		orgField.addValueChangeListener(this);
				
		//MLookup orgLookup = MLookupFactory.get (ctx, m_WindowNo, 0, 3660, DisplayType.TableDir);
		//orgField = new WTableDirEditor(orgLookup, "AD_Org_ID", "", false, false, true);
		//orgField.addValueChangeListener(this);
		
		//AD_Client_ID=Env.getAD_Client_ID(Env.getCtx());
		AD_Org_ID=Env.getContextAsInt(Env.getCtx(), "#AD_Org_ID");
		int status_id=0;
		
		/*
		for (int i = 0; i < orgLookup.getSize(); i++)
	    {
        Object obj = orgLookup.getElementAt(i);
        	if (obj instanceof KeyNamePair)
        	{
         	
         		KeyNamePair lookupKNPair = (KeyNamePair) obj;
	             int y=lookupKNPair.getKey();
	             if(orgLookup.getSize()==2 && y!=-1)
	             {
	             	AD_Org_ID=lookupKNPair.getKey();
	             }
         	}
	    }*/
		 
		 //if(AD_Org_ID!=0)
		if(AD_Org_ID!=0)
		 {
				
				status_id=1;
				
		 }
		 else
		 {
			 status_id=0; 
		 }
		 setStatusID(status_id);
		 setOrgID(AD_Org_ID);// 11 Aug 09
		 
		
		
	}   //  dynParameter


	/**************************************************************************
	 * 	Create Selection Panel
	 */
	
	private void createSelectionPanel ()
	{
		orgLabel.setValue("Organization"); //17 June 09
		orgLabel.setTooltiptext(versionNo); // 04 Aug 09
		//locatorLabel.setValue(Msg.translate(Env.getCtx(), "M_Locator_ID"));
		dateLabel.setText(Msg.getMsg(Env.getCtx(), "Movement Date"));
		wareHouseLabel.setValue("Warehouse");
		locatorLabel.setValue("Location");
		Caption caption = new Caption("Location Selection"); //01 Aug 09

		Rows rows = null;
		Row row1 = null;
		//Grid parameterLayout = GridFactory.newGridLayout();
		Grid parameterLayout = new Grid();
		
		grpSelectionPanel.appendChild(parameterPanel);
		parameterPanel.setVisible(true);
		parameterLayout.setHeight("100%");
		parameterLayout.setHeight("100%");
		
		parameterPanel.appendChild(parameterLayout);
		parameterLayout.setVisible(true);
		rows = parameterLayout.newRows();
		
		row1 = rows.newRow();
		//row1.setStyle("border-width:0.1px;background-color :#E6E6FA");

		MOrg Org = new MOrg(Env.getCtx(),AD_Org_ID,null);
		//orgField.set
		orgField.setReadWrite(false);
		orgField.setValue(AD_Org_ID);
		row1.appendCellChild(orgLabel,1);
		orgLabel.setStyle("font-weight:bold");
		row1.appendCellChild(orgField.getComponent(),2);
		ZKUpdateUtil.setWidth(orgField.getComponent(), "100%");		

		//Date
		//row1.setSpans("1,1,1,3");
		///ad_warehouseFrom_id=Env.getContextAsInt(Env.getCtx(), "#M_Warehouse_ID");
		///KeyNamePair[] wareHouseKeyNamePair = getWareHouses("0");
		KeyNamePair[] wareHouseKeyNamePair = getWareHouses(AD_Org_ID);
		wareHouseField.setRows(1);
		wareHouseField.setMold("select");
		
		for (int i = 1; i < wareHouseKeyNamePair.length; i++)
		{
			wareHouseField.appendItem(wareHouseKeyNamePair[i].getName(), wareHouseKeyNamePair[i]);
			if(wareHouseKeyNamePair[i].getKey() !=-1)
			{
				int wh_ID=wareHouseKeyNamePair[i].getKey();
				
				if(wh_ID == ad_warehouseFrom_id) {
					wareHouseField.setSelectedIndex(i-1);
					ad_warehouseFrom_id=wh_ID;
				}
			}
		}
		row1.appendCellChild(wareHouseLabel,1);
		row1.appendCellChild(wareHouseField,2);
		wareHouseField.addEventListener(Events.ON_SELECT, this);
		wareHouseLabel.setStyle("font-weight:bold;");
		//wareHouseField.setWidth("98%");
		ZKUpdateUtil.setWidth(wareHouseField, "100%");		
		//row1 = rows.newRow();
		//row1.setStyle("border-width:0.1px;background-color :#E6E6FA");

		KeyNamePair[] locatorKeyNamePair = getLocators(""+ad_warehouseFrom_id);
		locatorField.setRows(1);
		locatorField.setMold("select");
//		locatorField.setName("selectionLicator");
		
		for (int i = 0; i < locatorKeyNamePair.length; i++)
		{
			locatorField.appendItem(locatorKeyNamePair[i].getName(), locatorKeyNamePair[i]);
		}

		//row1.appendCellChild(locatorLabel,1);
		//row1.appendCellChild(locatorField,3);
		locatorLabel.setStyle("font-weight:bold;");
		locatorField.addEventListener(Events.ON_SELECT, this);
		//locatorField.setWidth("98%");
		ZKUpdateUtil.setWidth(locatorField, "100%");	
		/*
		row1.appendChild(prodPlanLabel);
		prodPlanLabel.setStyle("font-weight:bold");

 		row1.appendChild(prodPlanField);
		
		prodPlanField.setRows(1);
		prodPlanField.setMold("select");
		prodPlanField.setName("type");
		KeyNamePair[] docTypeKeyNamePair = getProductionBatch();
		prodPlanField.setRows(1);
		prodPlanField.setMold("select");
		
		for (int i = 0; i < docTypeKeyNamePair.length; i++)
		{
			prodPlanField.appendItem(docTypeKeyNamePair[i].getName(), docTypeKeyNamePair[i]);
		}
		prodPlanField.setEnabled(true);
		prodPlanField.addActionListener(this);
		prodPlanField.setWidth("98%");
		*/
		
		row1.appendCellChild(reqNoLabel,1);
		reqNoLabel.setStyle("font-weight:bold");

 		row1.appendCellChild(reqNoField,3);
		
 		reqNoField.setRows(1);
 		reqNoField.setMold("select");
 		reqNoField.setName("type");
		KeyNamePair[] ReqNoNamePair = getProductionBatchMovement();
		
		for (int i = 0; i < ReqNoNamePair.length; i++)
		{
			reqNoField.appendItem(ReqNoNamePair[i].getName(), ReqNoNamePair[i]);
		}
		reqNoField.setEnabled(true);
		reqNoField.addActionListener(this);
		//reqNoField.setWidth("98%");
		ZKUpdateUtil.setWidth(reqNoField, "100%");	

		row1.appendCellChild(dateLabel,1);
		dateLabel.setStyle("font-weight:bold;");
		row1.appendCellChild(dateField.getComponent(),2);
		
		//=============Added by Shusmita on 10-03-2018=============
		//row1.appendChild(sentDocNoLabel);
		sentDocNoLabel.setStyle("font-weight:bold;");
		//row1.appendChild(sentDocNoField);
		sentDocNoField.addEventListener(Events.ON_CHANGE,this);
		
		Grid parameterLayout2 = new Grid();
		parameterLayout2.setHeight("100%");
		//parameterLayout2.setHeight("100%");
		
		parameterPanel.appendChild(parameterLayout2);
		rows = parameterLayout2.newRows(); 
		
		
		row1 = rows.newRow();
		row1 = rows.newRow();
		Label Desc =new Label();
		Desc.setValue("Description");
		Desc.setStyle("");
		row1.appendCellChild(Desc,1);
		description.setMultiline(true);
		row1.appendCellChild(description,6);
		Desc.setStyle("font-weight:bold;");
		description.setStyle("width:100%;height:100%;left:0%");
		parameterLayout2.setVisible(true);
		
		//mainLayout
		//	Enabled in ActionPerformed
		confirmPanel.setEnabled("Ok", false);
		
		//===by ayesha
		voidbtn.setStyle("height: 33px; position:absolute ;right:30%;");
		voidbtn.setImage(ThemeManager.getThemeResource("images/Process24.png"));
		voidbtn.setVisible(false); 
		voidbtn.setEnabled(true);
		voidbtn.addEventListener(Events.ON_CLICK, this);
		confirmPanel.appendChild(voidbtn);
		//end
	}	//	createSelectionPanel
	
	
	/**
	 * 	Get Array of ProductionBatch
	 *	@return ProductionBatch
	 */
	private KeyNamePair[] getProductionBatch()
	{
		int AD_Client_ID=Env.getAD_Client_ID(Env.getCtx());
		
		String sql = ""
			+"SELECT 	pb.M_ProductionBatch_id,pb.documentno ,rq.M_Warehouse_ID\n" + 
			"\n" + 
			"FROM  	M_ProductionBatch  pb\n" + 
			"	Join M_Requisition rq on (rq.M_ProductionBatch_ID = pb.M_ProductionBatch_ID)\n" + 
			"\n" + 
			"WHERE  	pb.isActive='Y' \n" + 
			"	and pb.docstatus='CO' and rq.docstatus='CO' \n" + 
			"	and (coalesce(TargetQty,0)-coalesce(QtyCompleted,0)) > 0 \n" + 
			"	and pb.AD_Client_ID="+AD_Client_ID+"\n" + 
			"	and rq.M_Warehouse_ID = "+ad_warehouseFrom_id+"\n" + 
			"	\n" + 
			"ORDER BY pb.documentno";	//17 June 09
					
		return DB.getKeyNamePairs(sql, true);
	}	//	getDocType
	
	/**
	 * 	Get Array of ProductionBatch
	 *	@return ProductionBatch
	 */
	private KeyNamePair[] getProductionBatchMovement()
	{
		int AD_Client_ID=Env.getAD_Client_ID(Env.getCtx());
		//MProductionBatch pb=new MProductionBatch(Env.getCtx(),M_ProductionBatch_id,null);

		/*String sql = ""
					+"SELECT distinct mv.M_Movement_id,documentno  FROM  M_Movement  mv " +
					" Join M_MovementLine mvl on (mvl.M_Movement_ID=mv.M_Movement_ID) "+
					" Join M_Locator loc on (loc.M_Locator_ID=mvl.M_Locator_ID) "+
					" Join M_Locator locTo on (locTo.M_Locator_ID=mvl.M_LocatorTo_ID) "+
					" Join M_WareHouse wh on (locTo.M_WareHouse_ID=wh.M_WareHouse_ID) "+
					" WHERE  mvl.isActive='Y' and docstatus='DR' and wh.isInTransit='Y' "
					+ " and M_ProductionBatch_id =  "+M_ProductionBatch_id
					+ " and mv.AD_Client_ID="+AD_Client_ID+" and mvl.M_Locator_ID != "+pb.getM_Locator_ID()
					+" ORDER BY documentno";	*/
		/*
		String sql="SELECT 	distinct rq.M_Requisition_id,documentno  \n" + 
				"\n" + 
				"FROM  	M_Requisition  rq \n" + 
				"	Join M_WareHouse wh on (rq.M_WareHouse_ID=wh.M_WareHouse_ID) \n" + 
				"	\n" + 
				"WHERE  	rq.docstatus='CO' \n" + 
				"	and rq.M_ProductionBatch_id = " + M_ProductionBatch_id+
				"	and rq.AD_Client_ID= " + AD_Client_ID+
				"	and rq.M_Warehouse_ID = "+ad_warehouseFrom_id+"\n" + 

				"	\n" + 
				"ORDER BY documentno";
		*/
		String sql="select m.T_Requisition_ID,m.documentno|| '_' || to_char(m.movementdate, 'DD-MM-YYYY')||' ('||wh.name||')' "
				+ " || '_' ||mp2.value ||'_'|| mp2.name ||'_'||mp.batchdocumentno "
				+ " "
				+ " from T_Requisition m "
				+ " Join M_WareHouse wh on (wh.M_WareHouse_ID=cast(m.M_WareHouseto_ID as INTEGER) )"
				+ " join m_productionbatch mp on(mp.m_productionbatch_id = m.m_productionbatch_id)\n"
				+ "				 join m_product mp2 on(mp2.m_product_id = mp.m_product_id) "
				+ " WHERE m.docstatus='DR' And m.M_Warehouse_ID= "+ad_warehouseFrom_id ;
		return DB.getKeyNamePairs(sql, true);
	}	//	getDocType
	
	/**
	 * 	Get Array of getLocators
	 *	@return locators
	 */
	private KeyNamePair[] getLocators(String wareHouseId)
	{
		String sql = ""
			+"SELECT M_Locator_ID,Value  FROM  M_Locator  " +
					"WHERE  M_Warehouse_ID="+wareHouseId
					//+" AND value like '%-RawMaterials%'"
					+" ORDER BY Value";	//17 June 09
			
		System.out.println("sql"+sql);
		return DB.getKeyNamePairs(MRole.getDefault().addAccessSQL(
			sql, "M_Locator", MRole.SQL_NOTQUALIFIED, MRole.SQL_RO), true);
	}	//	getWareHouses


	/**
	 * 	Get Array of getWareHouses
	 *	@return wareHouses
	 */
	/*private KeyNamePair[] getWareHouses(String orgId)
	{
		String sql = ""
			+"SELECT M_Warehouse_ID,name  FROM  M_Warehouse  " +
					"WHERE  AD_Org_ID="+AD_Org_ID
					+" AND value like '%Main Store%'"  // 13 June 10
					+" ORDER BY Value";//17 June 09
			
		//System.out.println("sql"+sql);
		return DB.getKeyNamePairs(MRole.getDefault().addAccessSQL(
			sql, "M_Warehouse", MRole.SQL_NOTQUALIFIED, MRole.SQL_RO), true);
	
	}*/
	
	private KeyNamePair[] getWareHouses( int  Org_ID)
	{
		boolean WHDate=false;
		int AD_User_ID = Env.getAD_User_ID(Env.getCtx());
		String sql1 = "select m_warehouse_id from T_ADwarehouse where ad_user_id="+AD_User_ID;
			PreparedStatement pstmt1 = null;
			ResultSet rs1 = null;
			try
			{
				pstmt1 = DB.prepareStatement(sql1, null);
				//pstmt1.setInt(1, org.getKey());
				rs1 = pstmt1.executeQuery();

				if (rs1.next())
				{
					WHDate=true;
					
				}
				rs1.close();
				pstmt1.close();

			}
			catch (SQLException ex)
			{
				log.log(Level.SEVERE, "getWarehouses", ex);
			}
			finally
			{
				DB.close(rs1, pstmt1);
				rs1 = null; pstmt1 = null;
			}
		//Rifat end
		String sql = ""
			+"SELECT w.M_Warehouse_ID,w.name  FROM  M_Warehouse w " ;
		if(WHDate) {
			sql=sql+" JOIN T_ADwarehouse t on (t.M_Warehouse_ID=w.M_Warehouse_ID AND t.AD_User_ID = "+AD_User_ID+" )";
		}
		sql=sql+			" WHERE w.AD_Org_ID = "+Org_ID+" and w.isactive ='Y' "
					//+ " name like '%Main Store%'"
					+ " ORDER BY w.Value";
			
		return DB.getKeyNamePairs(sql, true);
	
	}
	
	
	
	/**************************************************************************
	 * 	Create Main Panel.
	 * 	Called when changing Product
	 */
	
	private void createMainPanel ()
	{
		//log.config(": " + m_product);
		form.getChildren().clear();
		
		ll.clear();
		m_selectionList.clear();
		m_productList.clear();
		m_qtyList.clear();
		m_buttonGroups.clear();
		m_AvlQtyList.clear();
		//attributeset.clear();
		//m_attributesetInsFromList.clear();
		//m_locatorList.clear();
		m_MovQtyList.clear();
		m_attributesetInsList.clear();  //my codde 28 aug aded this line
		summaryMap.clear();
		LeftQtyBox.clear();
		moveLineLabelList.clear();
		
		form.appendChild(grpSelectionPanel);
		form.appendChild(grpSelectProd);
		form.appendChild(confirmPanel);
		confirmPanel.setStyle(" width:97%;right:3%");
		form.setBorder("normal");
		
		Caption title = new Caption(Msg.getMsg(Env.getCtx(), "Waiting Products"));
		grpSelectProd.getChildren().clear();
		grpSelectProd.appendChild(title);
		m_productLine=0;
		Object orgFieldValue = orgField.getValue();
		
		if((orgFieldValue != null && orgFieldValue.toString().length() > 0))
		{
			if(AD_Org_ID >0)
			{	
				addProductLines();
				confirmPanel.setEnabled("Ok", true);
			}
			else
			{
				confirmPanel.setEnabled("Ok", true);
			}
		}		
		else
		{
			confirmPanel.setEnabled("Ok", true);
		}
	}	//	createMainPanel

	
	public void addProductLines ()
	{
		
		if(productColRow !=null)
		{
			productColRow.getChildren().clear();
		}
		
		if(productRows !=null)
		{
			productRows.getChildren().clear();
		}

		if(productRow !=null)
		{
			productRow.getChildren().clear();
		}

		if(productListPanel !=null)
		{
			productListPanel.getChildren().clear();
		}
		
		if(summaryRow !=null)
		{
			summaryRow.getChildren().clear();
		}
		
		if(summaryRows !=null)
		{
			summaryRows.getChildren().clear();
		}
		if(LeftQtyBox != null)
		{
			LeftQtyBox.clear();
		}
		numberBox.clear();

		productList=this.getProductListWithOutAttribute(0);

		if(productList !=null && productList.size()>0)
		{
			productColRow =productRows.newRow();
			productColRow.setStyle("border-width:0.1px;background-color :#ADD8E6");

			Label t=new Label("SL");
			t.setStyle("font-weight:bold");
			productColRow.appendCellChild(t);
			
			t=new Label("Select");
			t.setStyle("font-weight:bold");
			productColRow.appendCellChild(t);
			
			t=new Label("Product Code");
			t.setStyle("font-weight:bold");
			productColRow.appendCellChild(t,3);

			t=new Label("Product Name");
			t.setStyle("font-weight:bold");
			productColRow.appendCellChild(t,5);
			
			t=new Label("UOM");
			t.setStyle("font-weight:bold");
			productColRow.appendCellChild(t);
			
			t=new Label("Available Qty");
			t.setStyle("font-weight:bold");
			productColRow.appendCellChild(t,2);
			
			t=new Label("Requisition Qty");
			t.setStyle("font-weight:bold");
			productColRow.appendCellChild(t,2);
			
			t=new Label("Delivered Qty");
			t.setStyle("font-weight:bold");
			productColRow.appendCellChild(t,2);
			
			t=new Label("Movement Qty");
			t.setStyle("font-weight:bold");
			productColRow.appendCellChild(t,2);
			
			//productColRow.appendChild(t);
			
			
			/*t=new Label("Left Quantity");
			t.setStyle("font-weight:bold");
			productColRow.appendChild(t);

			t=new Label("Received DocNo" );
			t.setStyle("font-weight:bold");
			productColRow.appendChild(t);
			
			
			t=new Label("From Location");
			t.setStyle("font-weight:bold");
			//productColRow.appendChild(t);
			
			
			t=new Label("Sent Document No");
			t.setStyle("font-weight:bold");
			//productColRow.appendChild(t);
			
			t=new Label("Movement Date");
			t.setStyle("font-weight:bold");
			//productColRow.appendChild(t);
			*/
	
			grpSelectProd.appendChild(productListPanel);
			productListPanel.setStyle("height:250px; width:100%; overflow:auto");
			productListPanel.appendChild(productLayout);
			BigDecimal total_AvlQty=Env.ZERO;
			for (int i = 0; i < productList.size(); i++)
			{
				int movementLine_ID = (Integer) productList.get(i);
				addDisplay (i+1,movementLine_ID);
			}
		}
	}	//	addBOMLines

	
	public ArrayList getProductListWithOutAttribute(int m_locatorfrom_id)
	{
		ArrayList data=new ArrayList();
		StringBuffer sql = new StringBuffer("");
		int AD_Client_ID=Env.getAD_Client_ID(Env.getCtx());

		sql = new StringBuffer("");
		sql.append("" +
				"select 	rql.T_RequisitionLine_ID " + 
				"from 	T_RequisitionLine rql" + 
				"	join m_product p on (p.m_product_id = rql.m_product_id)" + 
				" where rql.isActive='Y' and rql.T_Requisition_ID = "+T_Requisition_ID+ 
				" and (coalesce(rql.movementqty,0)-coalesce(rql.qtydelivered,0)) >0 "+ //added by ayesha
				" order by rql.T_Requisition_ID" +
			/*" select mvl.m_movementline_id "+
			" from m_movementline mvl" +
			" join m_product p on (p.m_product_id = mvl.m_product_id)" +
			" where mvl.m_Movement_id = "+M_Movement_ID+ //" and mv.docstatus = 'DR'" +
			" order by mvl.m_movementline_id "+*/
			"");

		System.out.println("getProductListWithOutAttribute sql.toString()$$$$$$$$$$$$::"+sql.toString());
		log.fine("InvSQL=" + sql.toString());
			try
			{
				PreparedStatement pstmt = DB.prepareStatement(sql.toString(), null);
				ResultSet rs = pstmt.executeQuery();
				while (rs.next())
				{
					data.add(rs.getInt(1));
				}
			rs.close();
			pstmt.close();
		}
		catch (SQLException e)
		{
			log.log(Level.SEVERE, sql.toString(), e);
		}

		//System.out.println("data::"+data);
		return data;
	}

	/**
	 * 	Add ProductLine to this.
	 * 	Calls addProductLines if added product 
	 * 	@param Vector ProductLine
	 * 	
	 */
	private void addProductLine (Vector productLine)
	{
		int productId=0;
		//String availableQty="";
		KeyNamePair pp=(KeyNamePair)productLine.get(1);
		productId=pp.getKey();
		MProduct product = new MProduct(Env.getCtx(),productId,null);		
			
		BigDecimal availableQty=(BigDecimal)productLine.get(2);
		
		String DocNo = (String)productLine.get(4);
		String FromLoc = (String)productLine.get(3);
		String RcvedDocNo = (String)productLine.get(5);
		Date MvDate = (Date)productLine.get(7);
		Integer row = (Integer)productLine.get(8);
			
		 if (product == null)
			return;
		
		//addDisplay (product,availableQty,DocNo,FromLoc,RcvedDocNo,MvDate,row);
	}	//	addProductLine

	/**
	 * 	Add Line to Display
	 *	@param parentM_Product_ID parent product
	 *	@param M_Product_ID product
	 *	@param bomType bom type
	 *	@param name name
	 *	@param lineQty qty
	 */

	WNumberEditor leftQty=null;
	//MProduct product,BigDecimal availableQty,String DocNo,String FromLoc,String RcvedDocNo,Date MvDate,Integer row
	private void addDisplay (int row,int movementLine_ID)
	{
		productRow =productRows.newRow();
		//select 
		if(row%2==0)
			productRow.setStyle("border-width:0.1px;background:#F0F8FF");
		else
			productRow.setStyle("border-width:0.1px;background: #F5F5F5");
		
		Label labelrow= new Label (""+row);
		productRow.appendCellChild(labelrow);
		
		boolean selected = true;
		String title = "";
		Checkbox cb = new Checkbox();
		cb.setSelected(true);
		cb.setEnabled(true);
		cb.addActionListener(this);		
		m_selectionList.add(cb);
		productRow.appendCellChild(cb);

		//MMovementLine mvl=new MMovementLine (Env.getCtx(),movementLine_ID,null);
		X_T_RequisitionLine mvl=new X_T_RequisitionLine (Env.getCtx(),movementLine_ID,null);

		MProduct product =new MProduct (Env.getCtx(),mvl.getM_Product_ID(),null);
		//	Add to List & display
		int M_Product_ID=mvl.getM_Product_ID();
		String productName=product.getName();
		m_productList.add (new Integer(M_Product_ID));
		
		//add product Name

		Label label = new Label(product.getValue());
		label.setTooltiptext(product.getName());
		productRow.appendCellChild(label,3);
		label.addEventListener(Events.ON_CLICK, this);
		label.setStyle("cursor: pointer; text-decoration: underline;font-weight:bold;color:blue");
        moveLineLabelList.add(label);

		Label label1 = new Label(product.getName());
		productRow.appendCellChild(label1,5);
		
		//Label label2 = new Label(product.getSKU());
		//productRow.appendChild(label2);
		
		int C_Uom_ID = product.getC_UOM_ID();
		MUOM uom = new MUOM(Env.getCtx(),C_Uom_ID,null);
		
		Label uomName = new Label(uom.getName());
		productRow.appendCellChild(uomName);

		
		BigDecimal availableQty=getAvlQty(mvl.getM_Product_ID());

		availableQty.setScale(3,BigDecimal.ROUND_DOWN);				
		df.setMaximumFractionDigits(3);
		df.setMinimumFractionDigits(2);
		df.setGroupingUsed(false);
		String available_qty=df.format(availableQty);
		System.out.println(available_qty);
		Label labelAvailableQty= new Label (available_qty);
		productRow.appendCellChild(labelAvailableQty.rightAlign(),2);
		m_AvlQtyList.add(available_qty);
		
		
		Label label2 = new Label(""+df.format(mvl.getMovementQty()));
		productRow.appendCellChild(label2.rightAlign(),2);
		
		///BigDecimal alreadyDeliveredQty=getAlreadyDeliveredQty(mvl.getM_Product_ID(),mvl.getM_Requisition_ID());
		Label label3 = new Label(""+mvl.getQtyDelivered().setScale(2,BigDecimal.ROUND_DOWN));
		productRow.appendCellChild(label3.rightAlign(),2);
		
		WNumberEditor prqtyField =  new WNumberEditor("prqtyField", false, false, true, DisplayType.Quantity, "");
		productRow.appendCellChild(prqtyField.getComponent(),2);
		prqtyField.setValue(Env.ZERO);
		prqtyField.setReadWrite(false);
		numberBox.add(prqtyField);
		

	}	//	addDisplay
	
	private BigDecimal getAlreadyDeliveredQty(int prod_id, int req_ID){

		StringBuffer sql = new StringBuffer("");
		int AD_Client_ID=Env.getAD_Client_ID(Env.getCtx());
		BigDecimal avlQty=Env.ZERO;

		sql.append( "select 	sum(mvl.movementQty)\n" + 
				"\n" + 
				"from 	M_Movement mv\n" + 
				"	Join M_MovementLine mvl on (mvl.M_Movement_ID = mv.M_Movement_ID)\n" + 
				"\n" + 
				"where 	mvl.isActive='Y' and mv.docstatus in ('CO','CL') and mv.poreference like '%Req : %' \n" + 
				"	and split_part(mv.poreference,'Req : ',2)='"+req_ID+"'\n" + 
				"	and M_Product_ID= "+prod_id+
				"   and mv.M_ProductionBatch_ID = "+M_ProductionBatch_id
				);

		System.out.println("checkAvlQty sql.toString()$$$$$$$$$$$$::"+sql.toString());
		log.fine("InvSQL=" + sql.toString());
		try
		{
			PreparedStatement pstmt = DB.prepareStatement(sql.toString(), null);
			ResultSet rs = pstmt.executeQuery();
			while (rs.next())
			{
				if(rs.getBigDecimal(1) != null)
					avlQty=rs.getBigDecimal(1);
			}
			rs.close();
			pstmt.close();
		}
		catch (SQLException e)
		{
			log.log(Level.SEVERE, sql.toString(), e);
		}
		return avlQty;
	
	}
	
	
	private BigDecimal getAvlQty(int prod_id){

		StringBuffer sql = new StringBuffer("");
		int AD_Client_ID=Env.getAD_Client_ID(Env.getCtx());
		BigDecimal avlQty=Env.ZERO;

		sql.append( "SELECT coalesce(sum(s.qtyonhand) ,0)  AS QtyAvailable  " +
				" FROM  m_warehouse w "+
				" JOIN M_Locator l ON (l.m_warehouse_id=w.m_warehouse_id) " +
				" JOIN M_StorageOnhand s  ON (l.M_Locator_ID=s.M_Locator_ID)" +
				"WHERE w.AD_Org_ID= " +AD_Org_ID +
				" AND w.AD_Client_ID= " +AD_Client_ID +
				" AND s.M_Product_ID =" +prod_id +
				" AND w.M_warehouse_id = "+ad_warehouseFrom_id+
				" and s.qtyonhand > 0 "
				);

		System.out.println("checkAvlQty sql.toString()$$$$$$$$$$$$::"+sql.toString());
		log.fine("InvSQL=" + sql.toString());
		try
		{
			PreparedStatement pstmt = DB.prepareStatement(sql.toString(), null);
			ResultSet rs = pstmt.executeQuery();
			while (rs.next())
			{
				if(rs.getBigDecimal(1) != null)
					avlQty=rs.getBigDecimal(1);
			}
			rs.close();
			pstmt.close();
		}
		catch (SQLException e)
		{
			log.log(Level.SEVERE, sql.toString(), e);
		}
		return avlQty;
	
	}
	
	private BigDecimal getAvlQtyWithAttrib(int prod_id, int locator_ID, int attributeSetInstance_ID){

		StringBuffer sql = new StringBuffer("");
		int AD_Client_ID=Env.getAD_Client_ID(Env.getCtx());
		BigDecimal avlQty=Env.ZERO;

		String extq = "";
		if(attributeSetInstance_ID > 0) {
			extq="  AND M_AttributeSetInstance_ID = "+attributeSetInstance_ID +" ";
		}
		
		sql.append( "SELECT coalesce(sum(s.qtyonhand) ,0)  AS QtyAvailable  " +
				" FROM  m_warehouse w "+
				" JOIN M_Locator l ON (l.m_warehouse_ID=w.m_warehouse_ID) "+
				" JOIN M_StorageOnhand s  ON (l.M_Locator_ID=s.M_Locator_ID)" +
				"WHERE w.AD_Org_ID= " +AD_Org_ID +
				" AND w.AD_Client_ID= " +AD_Client_ID +
				" AND s.M_Product_ID =" +prod_id +
				" AND l.M_Locator_ID="+locator_ID+
				extq+
				" and s.qtyonhand > 0 "
				);

		System.out.println("checkAvlQty sql.toString()$$$$$$$$$$$$::"+sql.toString());
		log.fine("InvSQL=" + sql.toString());
		try
		{
			PreparedStatement pstmt = DB.prepareStatement(sql.toString(), null);
			ResultSet rs = pstmt.executeQuery();
			while (rs.next())
			{
				if(rs.getBigDecimal(1) != null)
					avlQty=rs.getBigDecimal(1);
			}
			rs.close();
			pstmt.close();
		}
		catch (SQLException e)
		{
			log.log(Level.SEVERE, sql.toString(), e);
		}
		return avlQty;
	
	}

	/**************************************************************************
	 *	Action Listener
	 *  @param e event
	 */

	public void onEvent (Event e) throws Exception
	{
		log.config(e.getName());
		Object source = e.getTarget();
		Object orgFieldValue = orgField.getValue();
		
		//	Toggle Qty Enabled
		if (source instanceof Checkbox || source instanceof Radio)
		{
			cmd_selection (source);
			//	need to de-select the others in group	
			if (source instanceof Radio)
			{
				//	find Button Group
				Iterator it = m_buttonGroups.values().iterator();
				
				while (it.hasNext())
				{
					Radiogroup group = (Radiogroup)it.next();
					Enumeration en = (Enumeration) group.getChildren();
				
					while (en.hasMoreElements())
					{
						//	We found the group
						if (source == en.nextElement())
						{
							Enumeration info = (Enumeration) group.getChildren();
							
							while (info.hasMoreElements())
							{
								Object infoObj = info.nextElement();
								if (source != infoObj)
									cmd_selection(infoObj);
							}
						}
					}
				}
			}
			
			////////////////////////////////my enable okk
			enableOK();
			
		}	//	JCheckBox or JRadioButton
		else if (source == wareHouseField)
		{			
			ListItem listitemWareHouse = wareHouseField.getSelectedItem();
			KeyNamePair wareHouseFieldKeyNamePair = null;
			Object wareHouseFieldvalue=null;
			locatorField.removeAllItems();
			dispose();
			if (listitemWareHouse != null)
			{
				wareHouseFieldKeyNamePair = (KeyNamePair)listitemWareHouse.getValue();
				wareHouseFieldvalue= wareHouseFieldKeyNamePair.getKey();
				ad_warehouseFrom_id=Integer.valueOf( wareHouseFieldvalue+"").intValue();
				
				if(ad_warehouseFrom_id >0)
				{
					KeyNamePair[] keyNamePair = getLocators(""+ad_warehouseFrom_id);
					locatorField.removeAllItems();
					for (int i = 0; i < keyNamePair.length; i++)
					{
						locatorField.appendItem(keyNamePair[i].getName(), keyNamePair[i]);
					}
				}
				/*
				KeyNamePair[] docTypeKeyNamePair = getProductionBatch();
				prodPlanField.removeAllItems();
				
				for (int i = 0; i < docTypeKeyNamePair.length; i++)
				{
					prodPlanField.appendItem(docTypeKeyNamePair[i].getName(), docTypeKeyNamePair[i]);
				}
				*/
				reqNoField.removeAllItems();
				KeyNamePair[] ReqNoNamePair = getProductionBatchMovement();
				for (int i = 0; i < ReqNoNamePair.length; i++)
				{
					reqNoField.appendItem(ReqNoNamePair[i].getName(), ReqNoNamePair[i]);
				}
				
				M_ProductionBatch_id=0;
				T_Requisition_ID=0;
				//if(M_ProductionBatch_id>0)
				{
					createMainPanel();
					enableOK();
				}
			}
		}
		/*
		else if(source == locatorField)
		{
			ListItem listitemLocator = locatorField.getSelectedItem();
			KeyNamePair locatorFieldKeyNamePair = null;
			Object locatorFieldvalue=null;
			//locatorField.removeAllItems();
			dispose();
			if (listitemLocator != null)
			{
				locatorFieldKeyNamePair = (KeyNamePair)listitemLocator.getValue();
				locatorFieldvalue= locatorFieldKeyNamePair.getKey();
				m_locatorfrom_id=Integer.valueOf( locatorFieldvalue+"").intValue();
				
				
			}
			if((orgFieldValue != null && orgFieldValue.toString().length() > 0) && m_locatorfrom_id>0)
			{
				createMainPanel();
				enableOK();
			}
			
		}
		*/
		else if (source == sentDocNoField)
		{
			String docNo=(String)sentDocNoField.getValue();
			
			for (int i=0; i<m_selectionList.size() ; i++)
			{	
				Checkbox sb=(Checkbox)m_selectionList.get(i);
				
				Vector prLine=(Vector)productList.get(i);
				String RcvedDocNo = (String)prLine.get(5);
				
				if(docNo.equals(RcvedDocNo)){
					sb.setSelected(true);
				}
				else{
					sb.setSelected(false);
				}
				
			}
		}
		
		else if (source == prodPlanField)
		{
			M_ProductionBatch_id=0;
			reqNoField.removeAllItems();

			ListItem listitemWareHouse = prodPlanField.getSelectedItem();
			KeyNamePair wareHouseFieldKeyNamePair = null;
			Object wareHouseFieldvalue=null;
			
			if (listitemWareHouse != null)
			{
				wareHouseFieldKeyNamePair = (KeyNamePair)listitemWareHouse.getValue();
				wareHouseFieldvalue= wareHouseFieldKeyNamePair.getKey();
				M_ProductionBatch_id=Integer.valueOf( wareHouseFieldvalue+"").intValue();
			}	
			
			T_Requisition_ID=0;
			KeyNamePair[] ReqNoNamePair = getProductionBatchMovement();
			
			for (int i = 0; i < ReqNoNamePair.length; i++)
			{
				reqNoField.appendItem(ReqNoNamePair[i].getName(), ReqNoNamePair[i]);
			}
			if(M_ProductionBatch_id>0)
			{
				createMainPanel();
				enableOK();
			}

		}
		
		else if (source == reqNoField)
		{
			T_Requisition_ID=0;

			ListItem listitemWareHouse = reqNoField.getSelectedItem();
			KeyNamePair wareHouseFieldKeyNamePair = null;
			Object wareHouseFieldvalue=null;
			
			if (listitemWareHouse != null)
			{
				wareHouseFieldKeyNamePair = (KeyNamePair)listitemWareHouse.getValue();
				wareHouseFieldvalue= wareHouseFieldKeyNamePair.getKey();
				T_Requisition_ID=Integer.valueOf( wareHouseFieldvalue+"").intValue();
			}	
			
			if(T_Requisition_ID>0)
			{
				createMainPanel();
				voidbtn.setVisible(true); 
				enableOK();
				
			}

		}
		
		else if (source instanceof Label)
		{
			
			for (int i = 0; i < productList.size(); i++)
			{
				int movementLine_ID = (Integer) productList.get(i);
				Label ordrLabel=(Label)moveLineLabelList.get(i);
				WNumberEditor movQty=(WNumberEditor)numberBox.get(i);

				if (source == ordrLabel)
				{
					if(!isSelectionSelected(m_selectionList.get(i))){
			        	FDialog.error(m_WindowNo, form, "FillMandatory", " Line Not Selected ");
						return;
					}
					if(movementLine_ID > 0){
						ArrayList lineMap=new ArrayList();
						if(ll.containsKey(movementLine_ID))
							lineMap=(ArrayList)ll.get(movementLine_ID);						
						WMoveLineAttrList ss=new WMoveLineAttrList(m_WindowNo,movementLine_ID,lineMap,ad_warehouseFrom_id);
						ss.addEventListener(DialogEvents.ON_WINDOW_CLOSE, new EventListener<Event>() {

							@Override
							public void onEvent(Event event) throws Exception {
								
								if(ss.getList() != null && ss.getList().size() > 0)
									ll.put(movementLine_ID,ss.getList());
							
								System.out.println(ll);
								
								if(ll.containsKey(movementLine_ID)) {
									ArrayList lineMap1=(ArrayList)ll.get(movementLine_ID);	
									BigDecimal totalqty =Env.ZERO;
									for(int j=0;j<lineMap1.size();j++){
			      						Vector line1=(Vector)lineMap1.get(j);
							        	int C_OrderLine_ID = (Integer)line1.get(0);
							        	BigDecimal qty = (BigDecimal)line1.get(1);
							        	totalqty=totalqty.add(qty);
									}
									movQty.setValue(totalqty);
									ordrLabel.setStyle("cursor: pointer; text-decoration: underline;font-weight:bold;color: #229954");

								}
								else
								{
									X_T_RequisitionLine line1= new X_T_RequisitionLine(Env.getCtx(),movementLine_ID,get_TrxName());	
									BigDecimal totalqty =Env.ZERO;
			      						BigDecimal qty = (BigDecimal)line1.getMovementQty().subtract(line1.getQtyDelivered());
							        	totalqty=totalqty.add(qty);
									movQty.setValue(totalqty);
									ordrLabel.setStyle("cursor: pointer; text-decoration: underline;font-weight:bold;color: #229954");
								}
							}
						});
						
						

					}
					
				}				
			}			
		}
		//===by ayesha
		else if (source == voidbtn)
		{
			
			if(T_Requisition_ID <=0){
				FDialog.error(m_WindowNo, form, "Error", " Select Requisition No.");
				isEntered = false;
				return;
			}
			
			X_T_Requisition mv=new X_T_Requisition (Env.getCtx(),T_Requisition_ID,null);
			
			try {
				FDialog.ask(m_WindowNo, form,"Close Confirmation", "Requisition no: "+mv.getDocumentNo(), new Callback<Boolean>() {
					
					@Override
					public void onCallback(Boolean result) 
					{
							if(result)
							{
								try 
								{
									CloseRequisition();
								} 
								catch (Exception e) {
								// TODO: handle exception
								}
							}
					}
				});
			} catch (Exception e1) {
				// TODO: handle exception
			}
		}
		
		//end

		else if (confirmPanel.getButton("Ok").equals(e.getTarget()))
		{
			if(productList.size()!=0)
				move_isCheck();	
			else{
				FDialog.error(m_WindowNo, form, "Error", "No record has been found.");
			}
		}
		

		else if (confirmPanel.getButton("Cancel").equals(e.getTarget()))
		{
			SessionManager.getAppDesktop().closeActiveWindow();
		}
		else
		{
			System.out.println("AnyThing ELSEAnyThing ELSEAnyThing ELSEAnyThing ELSEAnyThing ELSEAnyThing ELSEAnyThing ELSEAnyThing ELSEAnyThing ELSEAnyThing ELSEAnyThing ELSE");
			
			if((orgFieldValue != null && orgFieldValue.toString().length() > 0))
			{
				createMainPanel();
				enableOK();
			}
		}
	}	//	actionPerformed
	
	int M_LocatorTO_ID=0;
	public void getLocator(int ad_wareh_id){

		M_LocatorTO_ID=0;
		BigDecimal cQty=Env.ZERO;
		StringBuffer sql = new StringBuffer("");
		int AD_Client_ID=Env.getAD_Client_ID(Env.getCtx());
		sql = new StringBuffer("");
		sql.append(""
				+"SELECT M_Locator_ID,Value  FROM  M_Locator  " +
				"WHERE  isActive='Y' And M_Warehouse_ID="+ad_wareh_id
				+" ORDER BY Value"
				);

		System.out.println("sql.toString()$$$$$$$$$$$$::"+sql.toString());
		log.fine("InvSQL=" + sql.toString());
			try
			{
				PreparedStatement pstmt = DB.prepareStatement(sql.toString(), null);
				ResultSet rs = pstmt.executeQuery();
				BigDecimal shortageQty=Env.ZERO;
				while (rs.next())
				{
					M_LocatorTO_ID=rs.getInt(1);
				}
			rs.close();
			pstmt.close();
		}
		catch (SQLException e)
		{
			log.log(Level.SEVERE, sql.toString(), e);
		}
	}

	/**
	 * 	Enable/disable OK on selection
	 *	
	 */
	private void move_isCheck()
	{
		try 
		{
			//Muntasim 23 May 09
			String isPeriodOpen=isPeriodOpen();
			if(isPeriodOpen!=null && !isPeriodOpen.equals(""))
			{
				isPeriodOpen="Period is not opened yet,Can not continue. <br>"+isPeriodOpen;
				FDialog.error(m_WindowNo, form, "Error", isPeriodOpen);
				isEntered=false;// 29 July 09
				return ;
			}

			BigDecimal TotalQty=Env.ZERO;
			BigDecimal TotalMovementQty=Env.ZERO;
			String productName="";
			MProduct product1=null; 
			String givenMovementList_msg="<b><font size=1>Confirm Movement Qty.</font></b>";
			givenMovementList_msg=givenMovementList_msg+"<br>" +
					"<table border='1'>" +
						"<tr>" +
						    "<td BGCOLOR='#C0C0C0'><font size=1>Product Name</font></td>"+
						    "<td BGCOLOR='#C0C0C0'><font size=1>Attribute Set Instance</font></td>"+
							"<td BGCOLOR='#C0C0C0'><font size=1>Available Quantity</font></td>" +
							"<td BGCOLOR='#C0C0C0'><font size=1>Movement Quantity</font></td>" +
							//"<td BGCOLOR='#33FFCC'><font size=1>DocNo</font></td>" +
						"</tr>";
			
			
			
			//  Locator To
			int M_WareHouseTo_ID =0;
			Object moveWarehouseFieldvalue =null;
			ListItem moveOrgFieldvalueListitem =moveWarehouseField.getSelectedItem();
			KeyNamePair moveOrgKeyNamePair = null;
			if (moveOrgFieldvalueListitem != null)
			{
				moveOrgKeyNamePair = (KeyNamePair)moveOrgFieldvalueListitem.getValue();
				moveWarehouseFieldvalue= moveOrgKeyNamePair.getKey();
			}
			if(moveWarehouseFieldvalue!=null)
			{
				M_WareHouseTo_ID = Integer.valueOf( moveWarehouseFieldvalue+"").intValue();
			}
			
			getLocatorTo(AD_Org_ID);
			if(locatorTo_ID <=0)
			{
				FDialog.error(m_WindowNo, form, "FillMandatory", "There is no transit location for this organization");
				return;	
			}

			if(productList.size()>0) {
				int moveLine_ID=(Integer)productList.get(0);
				X_T_RequisitionLine mvl=new X_T_RequisitionLine (Env.getCtx(),moveLine_ID,null);
				X_T_Requisition mv=new X_T_Requisition (Env.getCtx(),mvl.getT_Requisition_ID(),null);
				int M_warehouseTo_ID=mv.getM_WarehouseTo_ID();
				getLocator(M_warehouseTo_ID);
				if(M_LocatorTO_ID<1){
					MWarehouse wh=new MWarehouse(Env.getCtx(),M_warehouseTo_ID,null);
					FDialog.error(m_WindowNo,  "Error", "No Locator Id found For Warehoue "+wh.getName());
					return ;
				}
			}
			else {
				FDialog.error(m_WindowNo,  "Error", "No Product Forund");
				return ;
			}
			
			
			/*
			if(M_WareHouseTo_ID <= 0)//less than or equl
			{
				FDialog.error(m_WindowNo, this, "FillMandatory", "select Warehouse for movement");
				return;
			}*/
			
			
			//productList.clear();
			//productList=this.getProductListWithOutAttribute(m_locatorfrom_id);
			boolean isAtLeastOneSelected=false;
			HashMap locProdMap=new HashMap();
			
			for (int i=0; i<m_selectionList.size() ; i++)
			{
			if (isSelectionSelected(m_selectionList.get(i)))						
			{	
				isAtLeastOneSelected=true;
				int moveLine_ID=(Integer)productList.get(i);

				//MMovementLine mvl=new MMovementLine(Env.getCtx(),moveLine_ID,null);
				X_T_RequisitionLine mvl=new X_T_RequisitionLine (Env.getCtx(),moveLine_ID,null);

				WNumberEditor mov_Qty = (WNumberEditor)numberBox.get(i);
				BigDecimal movemntqty=(BigDecimal)mov_Qty.getValue();
				//BigDecimal availableQty=getAvlQty(mvl.getM_Product_ID(), mvl.getM_Locator_ID(),mvl.getM_AttributeSetInstance_ID());
				
				product1 = new MProduct(Env.getCtx(),mvl.getM_Product_ID(),null);
				productName=product1.getName();
			
				if(movemntqty == null)
				{
					FDialog.error(m_WindowNo, form, "Error", "Movement quantity is ZERO.");
					isEntered=false;// 29 July 09
					return;
				}
				
				/*if(availableQty.compareTo(movemntqty)<0)
				{					
					FDialog.info(m_WindowNo, form,"The product quantity is not available.");
					isEntered=false;
					return;
				}*/
				
				givenMovementList_msg=givenMovementList_msg+"" +
						"<tr>" +
							"<td><font size=-2>"+productName+"["+product1.getValue()+"]"+"</font></td>" ;
							
				
				if (ll.containsKey(moveLine_ID)){

  					ArrayList list1=(ArrayList)ll.get(moveLine_ID);
  					for(int j=0;j<list1.size();j++){
  						Vector line1=(Vector)list1.get(j);
			        	int attribute_ID = (Integer)line1.get(0);
			        	BigDecimal qty = (BigDecimal)line1.get(1);
			        	BigDecimal avlQty = (BigDecimal)line1.get(2);
			    		MAttributeSetInstance ats=new MAttributeSetInstance(Env.getCtx(),attribute_ID,null);
			    		int m_locatorfrom_id = (Integer)line1.get(3);

			        	if(qty.compareTo(Env.ZERO) == 0)
			        		continue;

						BigDecimal availableQty=getAvlQtyWithAttrib(mvl.getM_Product_ID(), m_locatorfrom_id,attribute_ID);
						if(availableQty.compareTo(qty) < 0){
		    				FDialog.error(m_WindowNo, form, "FillMandatory", "Qty not available for Product :"+product1.getName());
		    				confirmPanel.setEnabled("Ok", true);
		    				return;
						}	
						
						if(j == 0) {
							givenMovementList_msg=givenMovementList_msg+"" +
								"<td><font size=-2>"+ats.getDescription()+"</font></td>" +
								"<td><font size=-2>"+availableQty+"</font></td>" +
								"<td><font size=-2>"+qty+"</font></td>" +
							    "</tr>";
						}
						else {
							givenMovementList_msg=givenMovementList_msg+"" +
									 "<tr>"+
									"<td><font size=-2></font></td>" +
									"<td><font size=-2>"+ats.getDescription()+"</font></td>" +
									"<td><font size=-2>"+availableQty+"</font></td>" +
									"<td><font size=-2>"+qty+"</font></td>" +
								    "</tr>";
						}
      				}	
				}
      			else{
    			///	FDialog.error(m_WindowNo, form, "FillMandatory", "No qty entered for Product : "+product1.getName());
    			///	confirmPanel.setEnabled("Ok", true);
    			///	return;
      			}

			}
			
			}
			
			
			

			//if no row selected		
			if(!isAtLeastOneSelected)
			{
				FDialog.error(m_WindowNo, form, "Error", "No record has been selected.Please click on Cancel to exit.");
				isEntered=false;// 29 July 09
				return;
			}

			
			givenMovementList_msg=givenMovementList_msg+"</table>";
			givenMovementList_msg=givenMovementList_msg+"<table>";
			/*boolean ask=FDialog.ask(m_WindowNo, form, givenMovementList_msg);
			if(ask)
			{	
				// 12 July 09
				if(!isSave)
				{	
					cmd_save();
				}
				else
				{
					info="Record Already Saved.";
					FDialog.info(m_WindowNo, form, info);
				}
				isEntered=false;// 29 July 09
			}
			else
			{
				isEntered=false;// 29 July 09
				return;
			}*/
			try {
				FDialog.ask(m_WindowNo, form,"",givenMovementList_msg, new Callback<Boolean>() {
					
					@Override
					public void onCallback(Boolean result) 
					{
							if(result)
							{
								if(!isSave)
								{	
									info="";
									cmd_save();
									if(isSave)
									{	
										if(info !=null && !info.equals(""))
										{
											//01 Sep 09				
											//FDialog.info(m_WindowNo, form, info);
											//=======report print 
											int doc_ID= print_rec_ID;
											   try {
													FDialog.ask(m_WindowNo, form,info+"\n Make sure your printer is ready. <br>", new Callback<Boolean>() {
														
														@Override
														public void onCallback(Boolean result) 
														{
																if(result)
																{
																	printReport(doc_ID, "MFG Transfer Note");
																}
																
																createMainPanel();
																isSave= false;
																												
														}

														
													});
												} catch (Exception e2) {
												}
										}
									/*
									 * createMainPanel(); isSave= false;
									 */
										/*try
										{
											SessionManager.getAppDesktop().closeActiveWindow();
										}
										catch (Exception e3) 
										{
											System.out.println("Active Desktop closing exception e3:::"+e3.getMessage());
										}*/
									}
									else{
										if(info !=null && !info.equals(""))
										{
											FDialog.error(m_WindowNo, form, "Rollbacked:",info);info="";												
										}
									}
								}
								else
								{
									info="Record Already Saved.";
									FDialog.info(m_WindowNo, form, info);
								}
								isEntered=false;// 29 July 09
							}
							else{
								isEntered=false;// 29 July 09
								return;
							}
					}
				});
			} 
			catch (Exception e) {
				
			}
			//
				
			
		} catch (Exception e1) 
		{
			e1.printStackTrace();
		}
		
	}
	
	
	private void enableOK()
	{
		//	Enable OK
		boolean OK = false;
		Object orgFieldValue = orgField.getValue();

		   if ((orgFieldValue != null && orgFieldValue.toString().length() > 0))
		   {
			   OK=true;
		   }
		   else
		   {
			   OK=false;
		   }
		confirmPanel.setEnabled("Ok", OK);
	}
	/**
	 * 	Enable/disable qty based on selection
	 *	@param source JCheckBox or JRadioButton
	 */
	
	private void cmd_selection (Object source)
	{
		for (int i = 0; i < m_selectionList.size(); i++)
		{
			if (source == m_selectionList.get(i))
			{
				boolean selected = isSelectionSelected(source);

				//WNumberEditor movQty = (WNumberEditor)numberBox.get(i);
				//movQty.setReadWrite(selected);
				return;
			}
		}
		log.log(Level.SEVERE, "not found - " + source);
	}	//	cmd_selection

	/**
	 * 	Is Selection Selected
	 *	@param source CheckBox or RadioButton
	 *	@return true if selected
	 */
	
	private boolean isSelectionSelected (Object source)
	{
		boolean retValue = false;
		
		if (source instanceof Checkbox)
			retValue = ((Checkbox)source).isChecked();
		else if (source instanceof Radio)
			retValue = ((Radio)source).isChecked();
		else
			log.log(Level.SEVERE, "Not valid - " + source);
		
		return retValue;
	}	//	isSelected

	/**************************************************************************
	 * 	Save Selection
	 * 	@return true if saved
	 * @throws Exception 
	 */
	
	//private boolean isSave=false;
	private void cmd_save() //throws Exception
	{
		save_Move();
		//return isSave;
	}	//	cmd_save
	
	
	private void save_Move() //throws Exception
	{
		
		//get current timestamp
		Timestamp now = new Timestamp(System.currentTimeMillis()); 
		Timestamp DateTrx = (Timestamp)dateField.getValue();
		//  Organization
		Object orgFieldvalue  = null;
		orgFieldvalue = orgField.getValue();
		//int AD_Org_ID = Integer.valueOf( orgFieldvalue+"").intValue();


		//  Locator To
		int M_WareHouseTo_ID =0;
		Object moveWarehouseFieldvalue =null;
		ListItem moveWarehouseFieldvalueListitem = moveWarehouseField.getSelectedItem();
		KeyNamePair moveOrgKeyNamePair = null;
		if (moveWarehouseFieldvalueListitem != null)
		{
			moveOrgKeyNamePair = (KeyNamePair)moveWarehouseFieldvalueListitem.getValue();
			moveWarehouseFieldvalue= moveOrgKeyNamePair.getKey();
		}
		if(moveWarehouseFieldvalue!=null)
		{
			M_WareHouseTo_ID = Integer.valueOf(moveWarehouseFieldvalue+"").intValue();
		}

		/*
		if(M_WareHouseTo_ID <= 0)//less than or equl
		{
			FDialog.error(m_WindowNo, this, "FillMandatory", "select warehouse for movement");
			return;
		}*/


		Object wareHouseFieldvalue =null;
		ListItem wareHouse_listitem = wareHouseField.getSelectedItem();
		KeyNamePair wareHouseFieldKeyNamePair = null;
		int M_Warehouse_ID=0;
		if (wareHouse_listitem != null)
		{
			wareHouseFieldKeyNamePair = (KeyNamePair)wareHouse_listitem.getValue();
			wareHouseFieldvalue= wareHouseFieldKeyNamePair.getKey();
		}
		if(wareHouseFieldvalue!=null)
		{
			M_Warehouse_ID = Integer.valueOf(wareHouseFieldvalue+"").intValue();
		}
		
		MMovement mMovement =null;
		boolean isMovementCreated=false;
		BigDecimal TotalQty=Env.ZERO;
		BigDecimal TotalMovementQty=Env.ZERO;
		String productName="";
		MProduct product1=null;
		//M_Movement_ID=0; // 01Sep 09
		//validations
		boolean is_save = true;
		boolean isAtLeastOneSelected=false;
		for (int i = 0; i < m_selectionList.size(); i++)
		{
			if (isSelectionSelected(m_selectionList.get(i)))
			{
				isAtLeastOneSelected=true;
				int moveLine_ID=(Integer)productList.get(i);

				//MMovementLine mvl=new MMovementLine(Env.getCtx(),moveLine_ID,null);
				X_T_RequisitionLine mvl=new X_T_RequisitionLine(Env.getCtx(),moveLine_ID,null);
				WNumberEditor mov_Qty = (WNumberEditor)numberBox.get(i);
				BigDecimal movemntqty=(BigDecimal)mov_Qty.getValue();
				//BigDecimal availableQty=getAvlQty(mvl.getM_Product_ID(), mvl.getM_Locator_ID(),mvl.getM_AttributeSetInstance_ID());
				
				product1 = new MProduct(Env.getCtx(),mvl.getM_Product_ID(),null);
				productName=product1.getName();
			
				if(movemntqty == null)
				{
					FDialog.error(m_WindowNo, form, "Error", "Movement quantity is ZERO.");
					isEntered=false;// 29 July 09
					return;
				}
				
				
				if (ll.containsKey(moveLine_ID)){

  					ArrayList list1=(ArrayList)ll.get(moveLine_ID);
  					for(int j=0;j<list1.size();j++){
  						Vector line1=(Vector)list1.get(j);
			        	int attribute_ID = (Integer)line1.get(0);
			        	BigDecimal qty = (BigDecimal)line1.get(1);
			        	BigDecimal avlQty = (BigDecimal)line1.get(2);
			    		MAttributeSetInstance ats=new MAttributeSetInstance(Env.getCtx(),attribute_ID,null);
			    		int m_locatorfrom_id = (Integer)line1.get(3);
			        	if(qty.compareTo(Env.ZERO) == 0)
			        		continue;

						BigDecimal availableQty=getAvlQtyWithAttrib(mvl.getM_Product_ID(), m_locatorfrom_id,attribute_ID);
						if(availableQty.compareTo(qty) < 0){
		    				FDialog.error(m_WindowNo, form, "FillMandatory", "Qty not available for Product :"+product1.getName());
		    				confirmPanel.setEnabled("Ok", true);
		    				return;
						}	
													
      				}	
				}
      			else{
    				FDialog.error(m_WindowNo, form, "FillMandatory", "No qty entered for Product : "+product1.getName());
    				confirmPanel.setEnabled("Ok", true);
    				return;
      			}
			}
		}		
		//if no row selected		
		if(!isAtLeastOneSelected)
		{
			FDialog.error(m_WindowNo, form, "Error", "No record has been selected.Please click on Cancel to exit.");
			return;
		}
		//start saving
		try{
			trx = Trx.get(Trx.createTrxName(trxName), true);
	      	trx.start();
			
			if(trx.isActive())
		     {	
				X_T_Requisition sendrequisition =null;
		     set_TrxName(trx.getTrxName());
		//	for all product lines
			boolean isSecondMovementCreated=false;
			MMovement umMovement=null;
			String descriptn="";
			descriptn= (String)description.getValue();

			//MProductionBatch pb= new MProductionBatch(Env.getCtx(),M_ProductionBatch_id,get_TrxName());
			int line=10;
			int uline=10;

			for (int i = 0; i < m_selectionList.size(); i++)
			{
				if (isSelectionSelected(m_selectionList.get(i)))
				{
					int M_Product_ID = ((Integer)m_productList.get(i)).intValue();
					
					WNumberEditor movQty = (WNumberEditor)numberBox.get(i);
					BigDecimal movementQty=(BigDecimal)movQty.getValue();

					int reqLine_ID=(Integer)productList.get(i);
					X_T_RequisitionLine reqLine = new X_T_RequisitionLine(Env.getCtx(),reqLine_ID,get_TrxName());
					X_T_Requisition requisition = new X_T_Requisition(Env.getCtx(),reqLine.getT_Requisition_ID(),get_TrxName());
					//int  m_requisition_id=reqLine.getM_Requisition_ID();
					
					if(!isMovementCreated)
					{
						mMovement = new MMovement (Env.getCtx(), 0, get_TrxName());
						mMovement.setDescription(descriptn);
						int C_DocType_ID=1000022;//Material Movement
						mMovement.setMovementDate(DateTrx);
						mMovement.setC_DocType_ID(C_DocType_ID);
						mMovement.setApprovalAmt(Env.ZERO);
						mMovement.setAD_Org_ID(AD_Org_ID);
						mMovement.setPOReference("Req : "+requisition.getDocumentNo());
						//mMovement.setDocumentNo(requisition.getDocumentNo());
						//mMovement.setM_ProductionBatch_ID(M_ProductionBatch_id);
						
						mMovement.setM_Warehouse_ID(ad_warehouseFrom_id);	
						//mMovement.setM_WarehouseTo_ID(ad_warehouseFrom_id);	
						
						boolean isSavemMovement=mMovement.save();
						if(!isSavemMovement)
						{
							info=info+"Movement not saved";
							is_save = false;
						}
						else
						{
							isMovementCreated = true;
						}
					}
					
					if(!isSecondMovementCreated)
					{
						umMovement = new MMovement (Env.getCtx(), 0, get_TrxName());
						umMovement.setDescription(descriptn);
						int C_DocType_ID=1000022;//Material Movement
						umMovement.setMovementDate(DateTrx);
						umMovement.setC_DocType_ID(C_DocType_ID);
						umMovement.setApprovalAmt(Env.ZERO);
						umMovement.setAD_Org_ID(AD_Org_ID);
						umMovement.setPOReference(mMovement.getDocumentNo());
						//mMovement.setDocumentNo(requisition.getDocumentNo());
						//umMovement.setM_ProductionBatch_ID(M_ProductionBatch_id);
						
						umMovement.setM_Warehouse_ID(transit_WH_ID);	
						umMovement.setM_WarehouseTo_ID(requisition.getM_WarehouseTo_ID());	
						mMovement.setM_WarehouseTo_ID(transit_WH_ID);
						
						boolean isSavemMovement=umMovement.save();
						if(!isSavemMovement)
						{
							info=info+"2nd Movement not saved";
							is_save = false;
						}
						else
						{
							isSecondMovementCreated = true;
							
							if(!mMovement.save()) {
								System.out.println("Movement not saved");
								is_save = false;
							}
						}
					}
					if(isMovementCreated && isSecondMovementCreated && is_save == true)
					{
						if (ll.containsKey(reqLine_ID)){
	
		  					ArrayList list1=(ArrayList)ll.get(reqLine_ID);
		  					
		  					for(int j=0;j<list1.size();j++){
		  						Vector line1=(Vector)list1.get(j);
					        	int attribute_ID = (Integer)line1.get(0);
					        	BigDecimal qty = (BigDecimal)line1.get(1);
					        	BigDecimal avlQty = (BigDecimal)line1.get(2);
					    		MAttributeSetInstance ats=new MAttributeSetInstance(Env.getCtx(),attribute_ID,null);
					    		int m_locatorfrom_id = (Integer)line1.get(3);
					        	if(qty.compareTo(Env.ZERO) == 0)
					        		continue;

					        	//====First Move
				        		MMovementLine mMovementLine=new MMovementLine(mMovement);
								mMovementLine.setM_Product_ID(reqLine.getM_Product_ID());
								mMovementLine.setM_Locator_ID(m_locatorfrom_id);
			
								mMovementLine.setM_AttributeSetInstance_ID(attribute_ID);
								mMovementLine.setM_LocatorTo_ID(locatorTo_ID);
								mMovementLine.setM_AttributeSetInstanceTo_ID(attribute_ID);

								mMovementLine.setMovementQty(qty);
								mMovementLine.setAD_Org_ID(reqLine.getAD_Org_ID());
								mMovementLine.setTargetQty(Env.ZERO);
								mMovementLine.setConfirmedQty(Env.ZERO);
								mMovementLine.setLine(line);
								//mMovementLine.setT_RequisitionLine_ID(reqLine_ID);
								mMovementLine.set_ValueOfColumn("T_RequisitionLine_ID", reqLine_ID);
								
								boolean isSavemMovementLine=mMovementLine.save();
								if(!isSavemMovementLine)
								{
									info=info+" Movement Line not saved";
									is_save = false;
								}
								else {
									line=line+10;
								}
								
								//====2nd Move						
								if(is_save == true)
								{
									MMovementLine umMovementLine=null;
									if(movementQty.compareTo(Env.ZERO)==1)
									{	
										umMovementLine=new MMovementLine(umMovement);
										umMovementLine.setM_Product_ID(M_Product_ID);
										umMovementLine.setM_Locator_ID(locatorTo_ID);					
										umMovementLine.setM_AttributeSetInstance_ID(attribute_ID);
										umMovementLine.setM_LocatorTo_ID(M_LocatorTO_ID);
										umMovementLine.setM_AttributeSetInstanceTo_ID(attribute_ID);			
										umMovementLine.setMovementQty(qty);
										umMovementLine.setAD_Org_ID(AD_Org_ID);
										umMovementLine.setTargetQty(Env.ZERO);
										umMovementLine.setConfirmedQty(Env.ZERO);
										umMovementLine.setLine(uline);
										//umMovementLine.setT_RequisitionLine_ID(reqLine_ID);
										umMovementLine.set_ValueOfColumn("T_RequisitionLine_ID", reqLine_ID);

										boolean isSaveuMovementLine=umMovementLine.save();
										if(!isSavemMovementLine)
										{
											info=info+" 2nd Movement Line not saved";
											is_save = false;
										}
										else {
											uline=uline+10;
										}
									}
								}
		      				}	
						}
					}	
					//=============by ayesha update qtydelivered for T_line
					if(is_save == true) {
						reqLine.setQtyDelivered(reqLine.getQtyDelivered().add(movementQty));
						if(!reqLine.save()){
							is_save=false;
							info=info+"\n<font color=red size=3>Error Requestline- :["+reqLine.getM_Product().getValue()+
									"-"+reqLine.getM_Product().getName()+
									"] Not Updated.\n";
						}
					}					
					//end
				}	
			}
			if(  is_save!=false){
				//X_T_Requisition requisition  = new X_T_Requisition (Env.getCtx(), getT_Requisition_ID,get_TrxName());
				int reqLine_ID=(Integer)productList.get(0);
				X_T_RequisitionLine reqLine = new X_T_RequisitionLine(Env.getCtx(),reqLine_ID,get_TrxName());
				X_T_Requisition requisition = new X_T_Requisition(Env.getCtx(),reqLine.getT_Requisition_ID(),get_TrxName());
				
				//===by ayesha --check deliveredQty for complete 
				String reference= requisition.getReferenceNo();
				if(reference != null && !reference.isEmpty() && !reference.isBlank()){					
					requisition.setReferenceNo(requisition.getReferenceNo()+","+mMovement.get_ID());
				}else {
					requisition.setReferenceNo(mMovement.get_ID()+"");
				}
						
				boolean alldelivered = getdeleiveredStatus(requisition);
				
				if(alldelivered) {
				//end ayesha
					requisition.setDocStatus(mMovement.DOCSTATUS_Completed);
					requisition.setRecord_ID(mMovement.get_ID());					
				}
				if(!requisition.save()){
					is_save=false;
					info=info+"\n<font color=red size=3>Error 4: request :"+requisition.getDocumentNo()+ "(Line Not Saved) Not Completed.\n"+"" +
					"The reason May be:"+Msg.translate(ctx,mMovement.getProcessMsg())+"\n Please Contact System Admin\n";
				}else {				
					sendrequisition = requisition;
				}
			}
			if(isMovementCreated && !mMovement.getDocStatus().equals("CO") && is_save == true)
			{	
				System.out.println("run process 1 start");
				String status = mMovement.completeIt();
				
				if(status  == "CO")
				{
					mMovement.setDocStatus(status);
					mMovement.save();
					System.out.println("run process 1 end\n\n\n\n\n\n======================================");
					isSave=true;
					is_save = true;
					info=info+"[MovementRef:"+mMovement.getDocumentNo()+"] \n";
					
					print_rec_ID= mMovement.get_ID();
				}
				else
				{
					info=info+"Movement Not Completed. \n";
					isSave=false;
					is_save = false;
				}
			}
			if(is_save == true)
			 {
				trx.commit();
			///	sendMailToUserForIssue(sendrequisition);
			    isSave = true;
			    //SessionManager.getAppDesktop().closeActiveWindow();			    
			    clearAll();			     
			 }
			else
			{
				isSave=false;
				try
				{
					trx.rollback();
				}
				catch(Exception e1)
				{
					System.out.println("trx Rollback Excep"+e1.getMessage());
				}
				System.out.println("Transaction has rollbacked");
				info="<br><font color=red>Error: Document Not Saved. Please try again.</font>";

			}
		   }
		   else { // Transaction is not active
			    System.out.println("Error :Transaction: "+get_TrxName()+ " is unable to Active.Please try again.");
				isSave = false;
				info=info+"<font color=red>Error :Transaction: "+get_TrxName()+" is unable to Active.Please try again.</font>";	
			}	
		  }catch (Exception e)
		   {
			    System.out.println("Organization Product Movement run process exception%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%% "+e.getMessage());
				isSave=false;
				System.out.println("Excep"+e.getMessage());
				try
				{
					trx.rollback();
				}
				catch(Exception e1)
				{
					System.out.println("trx Rollback Excep"+e1.getMessage());
				}
				System.out.println("Transaction has rollbacked");
				//No Production order created
				info="<br><font color=red>Error: Document Not Saved. Please try again.</font>";
		   }
		   finally{
			   if(trx != null) trx.close();
		   }	
		
	}	

	private void clearAll() {
		ll.clear();
	    T_Requisition_ID=0;		    
	    reqNoField.removeAllItems();
		KeyNamePair[] ReqNoNamePair = getProductionBatchMovement();
		
		for (int i = 0; i < ReqNoNamePair.length; i++)
		{
			reqNoField.appendItem(ReqNoNamePair[i].getName(), ReqNoNamePair[i]);
		}	    
	    createMainPanel();
		enableOK();
		//isSave=false;
		voidbtn.setVisible(false);		
	}


	/**************************************************************************
	 *  Property Listener
	 *  @param e event
	 */
	public void valueChange (ValueChangeEvent e)
	{
		String name = e.getPropertyName();
		Object value = e.getNewValue();
		System.out.println("name::"+name);
		if (value == null)
		{
			AD_Org_ID=0;
		}
		else
		{	
			if(((String)name).equals("AD_Org_ID"))
			{
				if(value !="")
				{	
					AD_Org_ID=Integer.parseInt((""+value));
					KeyNamePair[] keyNamePair = getWareHouses(AD_Org_ID);
					wareHouseField.removeAllItems();
					locatorField.removeAllItems();
					dispose();
					for (int i = 0; i < keyNamePair.length; i++)
					{
						wareHouseField.appendItem(keyNamePair[i].getName(), keyNamePair[i]);
						//moveWarehouseField.appendItem(keyNamePair[i].getName(), keyNamePair[i]);
					}
				}
				else
				{
					AD_Org_ID=0;
					wareHouseField.removeAllItems();
				}
			}
		}
		if(((String)name).equals("productAmt"))
		{
			for(int i=0;i<m_selectionList.size();i++)
			{
				if (isSelectionSelected(m_selectionList.get(i)))						
				{	
					Vector prLine=(Vector)productList.get(i);
					BigDecimal availableQty=(BigDecimal)prLine.get(2);
					WNumberEditor mov_Qty = (WNumberEditor)numberBox.get(i);
					BigDecimal movemntqty=(BigDecimal)mov_Qty.getValue();
					if(movemntqty == null)
					{
						continue;
					}
					if(movemntqty.compareTo(availableQty)==1 || movemntqty.compareTo(Env.ZERO) == -1)
					{
						FDialog.info(m_WindowNo, form,"The product quantity is not available.");
						mov_Qty.setValue(null);
						isEntered=false;
						return;
						
					}
					BigDecimal LeftQty = availableQty.subtract(movemntqty);
					//leftQty = 
					WNumberEditor pp=(WNumberEditor)LeftQtyBox.get(i);
					pp.setValue(LeftQty);
					//LeftQtyBox.set(i, LeftQty);
					
				}
				
			}
			
		}
		
		/*
		KeyNamePair[] keyNamePair = getWareHouses(""+AD_Org_ID);
		wareHouseField.removeAllItems();
		//locatorField.removeAllItems();
		dispose();
		for (int i = 0; i < keyNamePair.length; i++)
		{
			wareHouseField.appendItem(keyNamePair[i].getName(), keyNamePair[i]);
		}*/
	}   //  vetoableChange
	
	
	/**
	 *  Check if the accounting period is opened/closed
	 *  
	 *  @author Muntasim
	 *  @date 23 May 09
	 */
	private String isPeriodOpen() throws Exception
	{
		//Muntasim 20 May
		String isPeriodOpen="";
		Timestamp DateTrx = (Timestamp)dateField.getValue();
		if (!MPeriod.isOpen(Env.getCtx(), DateTrx, MDocType.DOCBASETYPE_MaterialMovement))
		{
			isPeriodOpen = "Error : PeriodClosed ";
			
		}
		return isPeriodOpen;
	}
	
	  /*
	 * @date 17 June 09
	 */
	public int getStatusID()
	{
		return statusID;
	}
	
	/*
	 * @date 17 June 09
	 */
	public void setStatusID(int status_id)
	{
		statusID=status_id;
	}




	
	
	/*
	 * @date 11 Aug 09
	 */
	public int getOrgID()
	{
		return orgID;
	}
	
	/*
	 * @date 11 Aug 09
	 */
	public void setOrgID(int org_id)
	{
		orgID=org_id;
	}
	
	
	/*
	 * Muntasim 
	 * 21 Dec 09
	 * 
	 */
	public void clearSelection()
	{
		if(productColRow !=null)
		{
			productColRow.getChildren().clear();
		}
		
		if(productRows !=null)
		{
			productRows.getChildren().clear();
		}

		if(productRow !=null)
		{
			productRow.getChildren().clear();
		}
		
		if(summaryRow !=null)
		{
			summaryRow.getChildren().clear();
		}
		
		if(summaryRows !=null)
		{
			summaryRows.getChildren().clear();
		}
		
		if(productListPanel !=null)
		{
			productListPanel.getChildren().clear();
		}
	}
	
	/**
	 * 	Set Trx
	 *	@param trxName transaction
	 */
	public void set_TrxName (String trxName)
	{
		m_trxName = trxName;
	}	//	setTrx

	/**
	 * 	Get Trx
	 *	@return transaction
	 */
	public String get_TrxName()
	{
		return m_trxName;
	}	//	getTrx
	
	private ArrayList product_AttributeIns_ID(int m_pro_ID){

		ArrayList data=new ArrayList();
		StringBuffer sql = new StringBuffer("");
		int AD_Client_ID=Env.getAD_Client_ID(Env.getCtx());
		int loginWarHouse=Env.getContextAsInt(Env.getCtx(), "#M_Warehouse_ID");
		String sqlExt1="";
		
		BigDecimal zero=Env.ZERO;
		sql = new StringBuffer("");
		sql.append( "SELECT s.M_Locator_ID,asi.M_AttributeSetInstance_ID, " +
				"coalesce(sum(s.qtyonhand) ,0)  AS QtyAvailable  " +
				"FROM  m_warehouse w JOIN M_Locator l ON (l.m_warehouse_ID=w.m_warehouse_ID) JOIN M_StorageOnhand s  ON (l.M_Locator_ID=s.M_Locator_ID)" +
				" JOIN M_AttributeSetInstance asi ON (s.M_AttributeSetInstance_ID=asi.M_AttributeSetInstance_ID) " +
				"WHERE w.AD_Org_ID= " +AD_Org_ID +
				" AND w.AD_Client_ID= " +AD_Client_ID +
				" AND s.M_Product_ID =" +m_pro_ID +
				" AND l.m_warehouse_id=" +loginWarHouse +
				" and asi.M_AttributeSetInstance_ID!=0"+
				"  and s.qtyonhand!=0 "+
				" group by s.M_Locator_ID,asi.M_AttributeSetInstance_ID,asi.guaranteedate " +
				"order by asi.guaranteedate");


		System.out.println("getProductinfo sql.toString()$$$$$$$$$$$$::"+sql.toString());
		log.fine("InvSQL=" + sql.toString());
		Boolean conf=false;
			try
			{
				PreparedStatement pstmt = DB.prepareStatement(sql.toString(), null);
				ResultSet rs = pstmt.executeQuery();
				while (rs.next())
				{
					if(rs.getBigDecimal(3).compareTo(Env.ZERO)==1)
					{
						Vector<Object> line = new Vector<Object>();
						
						line.add(rs.getInt(1));
						line.add(rs.getInt(2));
						line.add(rs.getBigDecimal(3));
				
						System.out.println("order Product----------------------"+line);						
						data.add(line);
					}
					
				}
			rs.close();
			pstmt.close();
		}
		catch (SQLException e)
		{
			log.log(Level.SEVERE, sql.toString(), e);
		}
		return data;
	
	}
	
	private void getLocatorTo(int warehouse_id)
	{
		//String sql = "" +"select m_locator_id from m_locator where m_warehouse_id="+warehouse_id;
		String sql = " " +
				" SELECT m_locator.m_locator_id,m_locator.value,m_locator.m_warehouse_id   from m_locator "+
				" join m_warehouse  on (m_warehouse.m_warehouse_id = m_locator.m_warehouse_id) "+
				" where m_warehouse.isintransit = 'Y' and m_warehouse.ad_org_id = '"+AD_Org_ID+"'" +
				" order by m_locator.value";
		System.out.println(sql);
		try
		{
			PreparedStatement pstmt = DB.prepareStatement(sql.toString(), null);
			ResultSet rs = pstmt.executeQuery();
			while (rs.next())
			{
				locatorTo_ID=rs.getInt(1);
				transit_WH_ID= rs.getInt(3);
			}
		rs.close();
		pstmt.close();
		}
		catch (SQLException ex)
		{
			log.log(Level.SEVERE, sql.toString(), ex);
		}	
	}
	
	//==Added by Ayesha for email
	public void sendMailToUserForIssue(X_T_Requisition requisition)
	{
		int AD_Client_ID=Env.getContextAsInt(Env.getCtx(), "#AD_Client_ID");
		int user_id=0;
		int mailText_ID=0;
		PO	m_po= null;
		String sql = " select ad_user_ID from  T_ADWarehouse where M_Warehouse_ID = " + requisition.getM_WarehouseTo_ID()+
				" and isactive ='Y' ";
				
				
				/*"select usr.emailto_ID " + 
				" from t_userassignmentproduction usr " + 
				" join t_requesttype req on(usr.t_requesttype_ID = req.t_requesttype_ID) " + 
				" where req.requestlist ='IssueMaterialToWIPStore' and usr.emailto_ID>0  and usr.isActive ='Y'  ";
				*/
		PreparedStatement pstmt = null;
		ResultSet rs = null;
		try
		{
			pstmt = DB.prepareStatement(sql, get_TrxName());
			rs = pstmt.executeQuery();
			while (rs.next())
			{
				user_id = rs.getInt(1);
				
				MUser to = new MUser(Env.getCtx(), user_id, get_TrxName());
				//String Subject = " Waiting For Approval "+ ": " + getDocumentNo();
				if (to.isNotificationEMail()) {
					MClient client = MClient.get(Env.getCtx(),AD_Client_ID );
					if(mailText_ID==0)
						mailText_ID=getMailTemplate("IssueMaterialToWIPStore",client.getAD_Client_ID());
					
					if(mailText_ID > 0) {
						
						MWarehouse warehouse = new MWarehouse(Env.getCtx(), requisition.getM_WarehouseTo_ID(),get_TrxName());
						m_po = requisition;
						MMailText mailtext = new MMailText(Env.getCtx(),mailText_ID,null);
						mailtext.setPO(m_po);
						String subject = mailtext.getMailHeader()+"- "+warehouse.getName();			
						String message = mailtext.getMailText(true);
						
						
						
						Env.setContext(Env.getCtx(), "#WName", warehouse.getName());
						message = Env.parseVariable(message, m_po, to.get_TrxName(), true);
						Env.setContext(Env.getCtx(), "#WName", "");
						message=message+"\n-----\n";
						
						//String sendmessage = "RM/PM Request No: "+requisition.getDocumentNo()+" received for Order: "+OrderNo+" "+message+"\n-----\n" ;
						
						String tomail = to.getEMail();
			
						boolean isSendEmail=client.sendEMail(tomail, subject, message, null);
						
					}
					
				}
			}
			rs.close();
			pstmt.close();
			pstmt = null;
		}
		catch (SQLException e)
		{
			throw new DBException(e, sql);
		}
		finally
		{
			DB.close(rs, pstmt);
			rs = null; pstmt = null;
		}

	}
	
	public int getMailTemplate (String name, int client_ID)
	{
		int mailtext_id=0;
	
		String sql =   " Select R_MailText_ID "
				+ " from  R_MailText "
				+ " where 	AD_Client_ID="+client_ID
				+ " and lower(name) = '"+name.toLowerCase()+"'"
				+ " and isActive='Y' "
				;		

		try {
			PreparedStatement pstmt = DB.prepareStatement(sql,null);
			ResultSet rs = pstmt.executeQuery();
			if (rs.next()) {
				mailtext_id = rs.getInt(1);
			}

			rs.close();
			pstmt.close();
		} catch (SQLException e) {
			log.log(Level.SEVERE, sql, e);
		}
		
		return mailtext_id;
	}
	
	private boolean getdeleiveredStatus(X_T_Requisition requisition) {
		boolean Alldelivered = true;
		
		String sql =   " select coalesce(sum(ln.movementqty-ln.qtydelivered),0) " + 
				" from t_requisitionline ln " + 
				" join t_requisition req on(req.t_requisition_ID= ln.t_requisition_ID) " + 
				" where ln.t_requisition_ID = " + requisition.getT_Requisition_ID()+
				" group by ln.t_requisition_ID " ;
				
		try {
			PreparedStatement pstmt = DB.prepareStatement(sql,get_TrxName());
			String sqltrx= get_TrxName();
			ResultSet rs = pstmt.executeQuery();
			while (rs.next()) {
				
				BigDecimal remainQty= rs.getBigDecimal(1);
				if(remainQty.compareTo(Env.ZERO) >0 && Alldelivered==true) {
					Alldelivered=false;	
				}
			}

			rs.close();
			pstmt.close();
		} catch (SQLException e) {
			log.log(Level.SEVERE, sql, e);
		}
		
		return Alldelivered;
	}
	
	private void CloseRequisition(){

		try
		{
			
			boolean isCommit=true;
			//===============================Save=============================
			//Savepoint sp1=null;
			
			boolean isProcessed=false;
			//===============
			
			if(T_Requisition_ID <=0){
				FDialog.error(m_WindowNo, form, "Error", " Select Requisition No.");
				isEntered = false;
				return;
			}
			
			
			
			
			
			try{
				trx = null;
				trx = Trx.get(Trx.createTrxName(trxName), true);		      	
		      	trx.start();			
				
		      	if (trx.isActive()) {
					set_TrxName(trx.getTrxName());
		      	}
		      	else { // Transaction is not active
		      		info=info+ "<font color=red>Error :Transaction: "
							+ get_TrxName()
							+ " is unable to Active.Please try again after 5 Minutes.</font>";
					if (trx != null){
						trx.close();
						set_TrxName(null);
					}
					FDialog.info(m_WindowNo, form, info+"<br>"+"Order Not Save");
					return;
				}
				if(trx.isActive())
			     {	
					//set_TrxName(trx.getTrxName());
					//removeReservedQty();
					if(isCommit){
						
						X_T_Requisition mv=new X_T_Requisition (Env.getCtx(),T_Requisition_ID,get_TrxName());					
						
						mv.setDocStatus(mv.DOCSTATUS_Completed);
						if(!mv.save()) {
							
							isCommit=false;
							info=info+"\n<font color=red size=3>Error : request :"+mv.getDocumentNo()+ "(Line Not Saved) Not Closed.\n"+"" +
							"\n Please Contact System Admin\n";
						}					
					}
					if(isCommit){
						//trx.getConnection().commit();
						trx.commit();
						//FDialog.info(m_WindowNo, form, "Document Voided successfully.");
						//SessionManager.getAppDesktop().closeActiveWindow();
					}
					else
					{
						try
						{
							isCommit=false;
							//trx.getConnection().rollback(sp1);
							trx.rollback();
							System.out.println("Error");
							isSave=false;
							FDialog.error(m_WindowNo, "Error","Document not saved when closed."+info);
						}
						catch(Exception e1)
						{
							System.out.println("trx Rollback Excep"+e1.getMessage());
						}
					}
					
			     }
			  }//try
				catch (Exception e)
			   {
//					/isMovementCreated=false;
				    System.out.println("Document void run process exception%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%% "+e.getMessage());
					isSave=false;
					System.out.println("Excep"+e.getMessage());
					try
					{
						//trx.getConnection().rollback(sp1);
						trx.rollback();
					}
					catch(Exception e1)
					{
						System.out.println("trx Rollback Excep"+e1.getMessage());
					}
					System.out.println("Transaction has rollbacked");
					//No Production order created
					info="<br><font color=red>Error: Document Not Saved. Please try again.</font>";
			   }
			   finally{
				   if(isCommit==false){
					   FDialog.error(m_WindowNo,  "Error", "Request not Save.Please try again. <br> "+info);
				   }
				   else{
					   FDialog.info(m_WindowNo, form, "Document closed successfully.");
					  // SessionManager.getAppDesktop().closeActiveWindow();
					   SessionManager.getAppDesktop().closeActiveWindow();
					   
				   }
				   if(trx != null) 
					   trx.close();
				   trx=null;
			   }
			}
		catch (Exception e1) 
		{
			e1.printStackTrace();
		}
	
		
	
	}
	
	//end Ayesha
	private ProcessInfo m_pi = null;
	private int m_AD_Process_ID;
	private String m_Name = null;
	Trx trx1 = null;

	public boolean printReport(int  doc_ID, String reportname) {
		//
		m_AD_Process_ID = 0;
		m_Name = null;
		String sql = "SELECT Name, Description, Help, IsReport, ShowHelp,AD_Process_ID "
				+ "FROM AD_Process "
				+ "WHERE Name='"+reportname+"'";;
		try {
			PreparedStatement pstmt = DB.prepareStatement(sql, null);
			// pstmt.setInt(1, m_AD_Process_ID);
			ResultSet rs = pstmt.executeQuery();
			if (rs.next()) {
				m_Name = rs.getString(1);
				m_AD_Process_ID = rs.getInt(6);

			}

			rs.close();
			pstmt.close();
		} catch (SQLException e) {
			log.log(Level.SEVERE, sql, e);
			return false;
		}

		if (m_Name == null)
			return false;

		MPInstance instance = null;
		try {
			instance = new MPInstance(Env.getCtx(), m_AD_Process_ID, 0);
		} catch (Exception e) {
			return false;
		}
		Boolean ok = instance.save();
		Boolean okpara = false;
		MPInstancePara para = null;
		if (ok) {
			para = new MPInstancePara(Env.getCtx(),instance.getAD_PInstance_ID(), 0);
			para.setParameterName("T_Requisition_ID");
			para.setP_Number(doc_ID);
			okpara = para.save();
			log.fine(para.toString());
		} else {
			return false;
		}
		if (!okpara)
			return false;
		m_pi = new WProcessInfo(m_Name, m_AD_Process_ID);
		m_pi.setAD_User_ID(Env.getAD_User_ID(Env.getCtx()));
		m_pi.setAD_Client_ID(Env.getAD_Client_ID(Env.getCtx()));
		m_pi.setAD_PInstance_ID(instance.getAD_PInstance_ID());
		m_pi.setRecord_ID(doc_ID);

		int ii = Env.getContextAsInt(Env.getCtx(), m_WindowNo,
				"AD_PInstance_ID");
		int AD_Client_ID = Env.getContextAsInt(Env.getCtx(), "#AD_Client_ID");
		ReportStarter pp = new ReportStarter();
		trx1 = null;
		trx1 = Trx.get(Trx.createTrxName(trxName), true);
		pp.startProcess(ctx, m_pi, trx1);
		trx1.commit();
		trx1.close();

		return true;
	} // init
	
	
}