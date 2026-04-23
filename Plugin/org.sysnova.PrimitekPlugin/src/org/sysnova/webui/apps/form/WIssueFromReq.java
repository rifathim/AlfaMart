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

/***********************************************************************
 * 																		*
 * @work- This form to create payment for one or more than one invoice  *
 * 																		*
 * 																		*
 * @author Shusmita Nahid										        *
 * 																		*
 * @Sysnova Information Systems Limited									*
 *  																	*
 * @version v 1.0       May 10 , 2017 									*
 ***********************************************************************/

package org.sysnova.webui.apps.form;

import java.math.BigDecimal;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Savepoint;
import java.sql.Timestamp;
import java.text.DateFormat;
import java.text.DecimalFormat;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.Iterator;
import java.util.Properties;
import java.util.Vector;
import java.util.logging.Level;

import org.adempiere.webui.component.Checkbox;
import org.adempiere.webui.component.ConfirmPanel;
import org.adempiere.webui.component.Grid;
import org.adempiere.webui.component.Label;
import org.adempiere.webui.component.ListItem;
import org.adempiere.webui.component.Listbox;
import org.adempiere.webui.component.Panel;
import org.adempiere.webui.component.Row;
import org.adempiere.webui.component.Rows;
import org.adempiere.webui.component.Textbox;
import org.adempiere.webui.component.Window;
import org.adempiere.webui.editor.WDateEditor;
import org.adempiere.webui.editor.WEditor;
import org.adempiere.webui.editor.WNumberEditor;
import org.adempiere.webui.editor.WSearchEditor;
import org.adempiere.webui.editor.WTableDirEditor;
import org.adempiere.webui.event.ValueChangeListener;
import org.adempiere.webui.event.ValueChangeEvent;

import org.adempiere.webui.session.SessionManager;
import org.adempiere.webui.window.FDialog;
import org.compiere.model.MActivity;
import org.compiere.model.MAllocationHdr;
import org.compiere.model.MAllocationLine;
import org.compiere.model.MBPartner;
import org.compiere.model.MBank;
import org.compiere.model.MBankAccount;
import org.compiere.model.MClient;
import org.compiere.model.MDiscountSchemaBreak;
import org.compiere.model.MDocType;
import org.compiere.model.MElementValue;
import org.compiere.model.MInventory;
import org.compiere.model.MInvoice;
import org.compiere.model.MLookup;
import org.compiere.model.MLookupFactory;
import org.compiere.model.MMailText;
import org.compiere.model.MRequisition;
import org.compiere.model.MRequisitionLine;
import org.compiere.model.MStorageOnHand;
import org.compiere.model.MOrderLine;
import org.compiere.model.MOrg;
import org.compiere.model.MPInstance;
import org.compiere.model.MPInstancePara;
import org.compiere.model.MPayment;
import org.compiere.model.MPeriod;
import org.compiere.model.MProduct;
import org.compiere.model.MUOM;
import org.compiere.process.ProcessInfo;
///import org.compiere.report.ReportStarter;
import org.compiere.util.CLogger;
import org.compiere.util.DB;
import org.compiere.util.DisplayType;
import org.compiere.util.Env;
import org.compiere.util.KeyNamePair;
import org.compiere.util.Trx;
import org.sysnova.general.model.MInventoryExt;
import org.sysnova.model.MInventoryLineExt;
import org.sysnova.model.MRequisitionLineExt;
import org.zkoss.zk.ui.event.Event;
import org.zkoss.zk.ui.event.EventListener;
import org.zkoss.zk.ui.event.Events;
import org.zkoss.zk.ui.util.Clients;
import org.zkoss.zul.Caption;
import org.zkoss.zul.Groupbox;
import org.zkoss.zul.Radio;
import org.adempiere.util.Callback;
import org.adempiere.webui.apps.AEnv;

/*
 * by ayesha
 */
public class WIssueFromReq extends Window implements EventListener, ValueChangeListener {

	private static final long serialVersionUID = 1L;
	/** Optional Transaction */
	private String m_trxName = null;

	/** Logger */
	private static CLogger log = CLogger.getCLogger(WIssueFromReq.class);

	/** List of all selectors */
	private ArrayList m_selectionList = new ArrayList();
	private ArrayList invList = new ArrayList();
	private ArrayList invIDList = new ArrayList();

	private ConfirmPanel confirmPanel = new ConfirmPanel(true);

	private Groupbox grpSelectionPanel = new Groupbox();

	Trx trx = null;
	Properties ctx = Env.getCtx();
	String trxName = "WIssueFromReq";

	int orgID = 0;
	int m_C_BPartner_ID = 0;

	private String info = "";

	Grid productLayout = new Grid();

	Grid grptotalPanelLayout = new Grid();
	Rows productRows = grptotalPanelLayout.newRows();
	Row productRow = null;
	Row productColRow = null;

	private Groupbox grptotalPanel = new Groupbox();
	Panel parameterPanel = new Panel();
	Panel summaryListPanel = new Panel();
	Panel totalPanel = new Panel();

	// =====Schedule Info========
	private Label orgLabel = new Label();
	private WEditor orgField;

	private Label prodLabel = new Label("Product");
	private Label prodField = new Label();

	private Label grandTotalLabel = new Label("Total");
	private Label grandTotalField = new Label();

	private Label trxOrgLabel = new Label("Trx Org");
	private Listbox trxOrgField = new Listbox();

	private Label activityLabel = new Label("Activity");
	private Listbox activityField = new Listbox();

	private WNumberEditor issueQtyField = new WNumberEditor();

	private Label bpartnerLabel = new Label("Business Partner");
	private WSearchEditor bpartnerField = null;

	int C_Bank_Account_ID = 0;
	int C_Activity_ID = 0;
	int AD_TrxOrg_ID = 0;
	int C_Invoice_ID = 0;
	int C_Charge_ID = 0;
	int AD_Org_ID = 0;
	int C_BPartner_ID = 0;
	BigDecimal actualPayAmt = Env.ZERO;

	int statusID = 0;
	boolean isSave = false;
	String versionNo = "";

	String sa;
	Textbox amnt = new Textbox();
	BigDecimal total = Env.ZERO;
	BigDecimal t = Env.ZERO;
	BigDecimal gt = Env.ZERO;
	Checkbox cb = new Checkbox();
	boolean isAtLeastOneSelected;
	DecimalFormat df = new DecimalFormat("#,###.##");

	HashMap hm = new HashMap();
	int M_RequisitionLine_ID = 0;
	private int m_WindowNo;
	ArrayList prevlineMap = new ArrayList();
	BigDecimal m_issueQty = Env.ZERO;
	// ==================================

 	private WDateEditor soDateField = new WDateEditor();
	/////////////////////////////////////////////////////////////

 
	public WIssueFromReq(int window_no, int reqline_ID,BigDecimal issueQty) {
		m_WindowNo = window_no;
		M_RequisitionLine_ID = reqline_ID;
		m_issueQty = issueQty;
		initForm();
		this.setHeight("15%");
		this.setWidth("30%");

		AEnv.showWindow(this);
	}

	/**
	 * Initialize Panel
	 * 
	 * @param WindowNo window
	 * @param frame    parent frame
	 */

	protected void initForm() {
		log.info("");
		Env.setContext(Env.getCtx(), m_WindowNo, "", "");
		try {
			confirmPanel = new ConfirmPanel(true);
			dynParameter();
			confirmPanel.addActionListener(Events.ON_CLICK, this);
			createMainPanel();
			createSelectionPanel();

		} catch (Exception e) {
			log.log(Level.SEVERE, "", e);
		}
	} // init

	/**
	 * Initialize Parameter fields
	 * 
	 * @throws Exception if Lookups cannot be initialized
	 */

	private void dynParameter() throws Exception {
		Properties ctx = Env.getCtx();

		// Org
		MLookup orgL = MLookupFactory.get(Env.getCtx(), m_WindowNo, 0, 2163, DisplayType.TableDir);
		orgField = new WTableDirEditor("AD_Org_ID", false, false, true, orgL);
		orgField.addValueChangeListener(this);

		// BPartner
		int AD_Column_ID = 2893; // C_BPartner.C_BPartner_ID
		MLookup lookupBP = MLookupFactory.get(Env.getCtx(), m_WindowNo, 0, AD_Column_ID, DisplayType.Search);
		bpartnerField = new WSearchEditor("C_BPartner_ID", true, false, true, lookupBP);
		bpartnerField.addValueChangeListener(this);

		soDateField.setValue(Env.getContextAsDate(Env.getCtx(), "#Date"));
		
		df.setMinimumFractionDigits(2);
	} // dynParameter

	/**************************************************************************
	 * Create Selection Panel
	 */

	private void createSelectionPanel() {
		orgLabel.setValue("Org"); // 17 June 09

		Rows rows = null;
		Row row1 = null;

		Grid parameterLayout = new Grid();
		grpSelectionPanel.appendChild(parameterPanel);
		parameterPanel.setVisible(true);
		parameterLayout.setHeight("100%");
		parameterLayout.setHeight("100%");
		grpSelectionPanel.setVisible(true);

		parameterPanel.appendChild(parameterLayout);
		parameterLayout.setVisible(true);
		rows = parameterLayout.newRows();

		row1 = rows.newRow();
		row1.setStyle("border-width:0.1px;background:#F0F8FF");

		MRequisitionLine reql = new MRequisitionLine(Env.getCtx(), M_RequisitionLine_ID, null);

		row1.appendCellChild(prodLabel, 1);
		row1.appendCellChild(prodField, 2);
		prodField.setValue(reql.getM_Product().getName());
		
		Label t = new Label("Issue Date");
		row1.appendCellChild(t, 1);
		row1.appendCellChild(soDateField.getComponent(), 2);

		t = new Label("Issue Qty");
		row1.appendCellChild(t, 1);
		row1.appendCellChild(issueQtyField.getComponent(), 2);
		issueQtyField.setValue(m_issueQty);

		confirmPanel.setEnabled("Ok", true);

	} // createSelectionPanel

	/**************************************************************************
	 * Create Main Panel. Called when changing Product
	 */

	private void createMainPanel() {
		this.getChildren().clear();

		this.appendChild(grpSelectionPanel);
		this.setTooltiptext("www.sysnova.com");

		Caption c1 = new Caption("Requisition");
		grpSelectionPanel.appendChild(c1);
		this.appendChild(grpSelectionPanel);
		grpSelectionPanel.setStyle("background-color:#F5FFFA");

		confirmPanel.setStyle("height:30px; width:42.5%;top:70%; position:absolute; right:2%;overflow:auto");
		this.appendChild(confirmPanel);
		this.setBorder("normal");
		confirmPanel.setEnabled("Ok", true);

	} // createMainPanel

	/**************************************************************************
	 * Action Listener
	 * 
	 * @param e event
	 */
	HashMap lineMap = new HashMap();

	public void onEvent(Event e) throws Exception {
		log.config(e.getName());
		Object source = e.getTarget();

		if (source instanceof Checkbox || source instanceof Radio) {
			cmd_selection(source);
			enableOK();
		} // JCheckBox or JRadioButton
		else if (source instanceof Label) {
		} else if (confirmPanel.getButton("Ok").equals(e.getTarget())) {
			payment_isCheck();
		} else if (confirmPanel.getButton("Cancel").equals(e.getTarget())) {
			dispose();
		}
	}

	String contractNo = "";
	String docstatus = "";
	int c_bpartner_ID = 0;
	Date datestart = null;
	Date datefinish = null;
	int c_Order_ID = 0;
	String approved = "";

	// actionPerformed

	/**
	 * Enable/disable OK on selection
	 * 
	 */
	private void enableOK() {
		// Enable OK
		boolean OK = false;
		confirmPanel.setEnabled("Ok", true);
	}

	/**
	 * Enable/disable qty based on selection
	 * 
	 * @param source JCheckBox or JRadioButton
	 */

	ArrayList dataList = new ArrayList();

	private void payment_isCheck() {

		if (issueQtyField.getValue() == null) {
			FDialog.error(m_WindowNo, this, "Error", "Please Enter Issue Qty.");
			return;
		}

		BigDecimal issueQty = (BigDecimal) issueQtyField.getValue();
		// available Qty
		MRequisitionLine reql = new MRequisitionLine(Env.getCtx(), M_RequisitionLine_ID, null);
		MRequisition req = new MRequisition(Env.getCtx(), reql.getM_Requisition_ID(), null);
		MProduct mp = new MProduct(Env.getCtx(), reql.getM_Product_ID(), null);
		
		BigDecimal avalQty = getavailableQty(mp.get_ID(), req.getM_Warehouse_ID());

		if (issueQty.compareTo(avalQty) == 1) {
			FDialog.error(m_WindowNo, this, "Error", " Issue Qty not available in storage .");
			return;
		}
	
		//
		try {
			FDialog.ask(m_WindowNo, this, "Want To Issue?", "", new Callback<Boolean>() {

				@Override
				public void onCallback(Boolean result) {
					if (result) {
						cmd_save();
					} else {
					}
				}
			});
		} catch (Exception e) {
		}
		//
	}

	private void cmd_save() {
		Boolean IsCommit = true;
		info = "";
		String reqNo = "";
		Timestamp issueDate = (Timestamp) soDateField.getValue();
		int iui_docType_ID = org.compiere.util.DB.getSQLValue(get_TrxName(),
				"SELECT C_Doctype_ID FROM C_doctype WHERE name = 'Internal Use Inventory' AND AD_Client_ID=?",
				Env.getAD_Client_ID(Env.getCtx()));
		
		int charge_id = org.compiere.util.DB.getSQLValue(get_TrxName(),
				"SELECT C_Charge_ID FROM C_Charge WHERE name = 'Inventory Adjustment' AND AD_Client_ID=? ",
				Env.getAD_Client_ID(Env.getCtx()));
		
		//
		try {
			trx = Trx.get(Trx.createTrxName("WIssueFromReq"), true);
			trx.start();
			//
			if (trx.isActive()) {
				set_TrxName(trx.getTrxName());
				//
				MRequisitionLineExt reql = new MRequisitionLineExt(Env.getCtx(), M_RequisitionLine_ID, get_TrxName());
				ArrayList reservedset = new ArrayList();
				BigDecimal moveQty = Env.ZERO;
				BigDecimal storageQty = Env.ZERO;
				
				BigDecimal issueQty = (BigDecimal) issueQtyField.getValue();
				BigDecimal qtyToIUI = issueQty;
				//
				MInventoryExt mInventory = new MInventoryExt(Env.getCtx(), 0 , get_TrxName());
				mInventory.setAD_Org_ID(reql.getAD_Org_ID());
 				mInventory.setM_Warehouse_ID(reql.getM_Requisition().getM_Warehouse_ID());
				mInventory.setMovementDate(issueDate);
				mInventory.setC_DocType_ID(iui_docType_ID);
				mInventory.setDocAction(mInventory.DOCACTION_Complete);
				mInventory.setIsApproved(true);
				//mInventory.setDescription(descriptn.getValue());
				mInventory.setProcessed(false);
				
				if(!mInventory.save()) {
					IsCommit = false;
					info = info + "Issue Not done.";
				}else {
					// issue
					int LineNo = 10;
					//
					qtyToIUI = qtyToIUI.abs();
					
					// qty in inventory
					BigDecimal onHandComponent = MStorageOnHand.getQtyOnHand(reql.getM_Product_ID(), reql.getM_Requisition().getM_Warehouse_ID(), 0,
							get_TrxName());
					if (onHandComponent.signum() < 0)
						onHandComponent = BigDecimal.ZERO;

					if (qtyToIUI.compareTo(onHandComponent) == 1) {
						info = info + "error creating Adjustment line ; product " + reql.getM_Product().getValue()
								+ " not saved. Qty not exists in Storage.";
						IsCommit = false;
					}
					//
					moveQty = Env.ZERO;
					MStorageOnHand[] storages = MStorageOnHand.getWarehouse(Env.getCtx(), reql.getM_Requisition().getM_Warehouse_ID(), reql.getM_Product_ID(),
							0, 0, true, null, true, get_TrxName());

					//
					for (MStorageOnHand storage : storages) {
						//
						storageQty = storage.getQtyOnHand();
						//
						BigDecimal reservedQty = Env.ZERO;
						for (int i = 0; (i < reservedset.size()) && IsCommit == true; i++) {
							Vector reservedLine = (Vector) reservedset.get(i);
							MStorageOnHand e_storage = (MStorageOnHand) reservedLine.get(0);
							if (e_storage.equals(storage)) {
								reservedQty = reservedQty.add((BigDecimal) reservedLine.get(1));
							}
						}
						//
						if (reservedQty.compareTo(Env.ZERO) == 1) {
							storageQty = storageQty.subtract(reservedQty);
						}
						//
						if (storageQty.compareTo(Env.ZERO) <= 0) {
							continue;
						}
						//
						if (storageQty.compareTo(qtyToIUI) >= 0) {
							//
							moveQty = qtyToIUI;
							qtyToIUI = Env.ZERO;
							//
						} else {
							qtyToIUI = qtyToIUI.subtract(storageQty);
							moveQty = storageQty;
						}

						if (IsCommit) {

							MInventoryLineExt mInventoryLine = new MInventoryLineExt(Env.getCtx(), 0, get_TrxName());
							boolean isSave_mInventoryLine = false;

							mInventoryLine.setM_Inventory_ID(mInventory.get_ID());
							mInventoryLine.setInventoryType("C");
							mInventoryLine.setAD_Org_ID(reql.getM_Requisition().getAD_Org_ID());
							mInventoryLine.setM_Product_ID(reql.getM_Product_ID());
							mInventoryLine.setQtyInternalUse(moveQty);
							mInventoryLine.setLine(LineNo);
							mInventoryLine.setM_Locator_ID(storage.getM_Locator_ID());
							mInventoryLine.setC_Charge_ID(charge_id);
							mInventoryLine.setProcessed(false);
							//
							mInventoryLine.setM_RequisitionLine_ID(M_RequisitionLine_ID);
							//
							isSave_mInventoryLine = mInventoryLine.save();

							if (!isSave_mInventoryLine) {
								IsCommit = false;
								info = info
										+ "\n<font color=red size=3>Error : Adjustment Line Not Saved .Product : "
										+ reql.getM_Product().getValue() + " \n";
							} else {
								LineNo += 10;
							}
						}
						//
						if (qtyToIUI.compareTo(Env.ZERO) != 1) {
							break;
						}
					}				
				}
				
				if(IsCommit) {
					reql.setQtyDelivered(issueQty);
					if(!reql.save()) {
						IsCommit = false;
						info = info
								+ "\n<font color=red size=3>Error : Requisition Line Not Saved. Product : "
								+ reql.getM_Product().getValue() + " \n";
					}
				}
				
 				//
				boolean isProcessed = false;
				if (IsCommit) {
					isProcessed = mInventory.processIt(mInventory.DOCACTION_Complete);
					if (isProcessed == false) {
						IsCommit = false;
						info = info + "<br>" + "\n<font color=red size=3>error : Adjustment :" + mInventory.getDocumentNo()
								+ "(Not Completed).\n" + "";
					} else {
						if (!mInventory.save()) {
							IsCommit = false;
							info = info + "<br>" + "\n<font color=red size=3>error : Adjustment :"
									+ mInventory.getDocumentNo() + "(Not Completed).\n" + "";
						} else {
							if (!mInventory.getDocStatus().equals(mInventory.DOCSTATUS_Completed)) {
								IsCommit = false;
								info = info + "<br>" + "\n<font color=red size=3>error : Adjustment :"
										+ mInventory.getDocumentNo() + "(Not Completed).\n" + "";
							}
						}
					}
				}
				
				//
				if (IsCommit == true) {
					trx.commit();
					info = "Issue Done Successfully. Document No: "+mInventory.getDocumentNo();
 					FDialog.info(m_WindowNo, this, "Message", info);
 					dispose();
				} else {
					System.out.println(":========Transaction rollbacking start=============");
					try {
						trx.rollback();
						info = info + " Transaction Rolled Back.Could not save.";
						FDialog.error(m_WindowNo, this, "Message", info);
					} catch (Exception e1) {
						System.out.println("trx Rollback Excep" + e1.getMessage());
					}
				}
			}
		} catch (Exception e) {
			e.printStackTrace();
			try {
				trx.rollback();
				info = info + " Transaction Rolled Back.Could not save.";
				FDialog.error(m_WindowNo, this, "Message", info);
			} catch (Exception e1) {
				System.out.println("trx Rollback Excep" + e1.getMessage());
			}
			System.out.println("trx Rollback Excep" + e.getMessage());
		} finally {
			if (trx != null) {
				trx.close();
				trx = null;
			}
		}
	}

	private BigDecimal getavailableQty(int m_pro_ID, int warehouse_ID) {

		StringBuffer sql = new StringBuffer("");
		BigDecimal qty = Env.ZERO;

		sql.append("SELECT coalesce(sum(s.qtyonhand) ,0) AS QtyAvailable FROM M_Storage s, M_Locator ml "
				+ " WHERE s.M_Product_ID =" + m_pro_ID + " AND s.m_locator_id=ml.M_Locator_ID "
				+ " AND ml.M_Warehouse_ID = " + warehouse_ID + "");

		System.out.println("getProductinfo sql.toString()$$$$$$$$$$$$::" + sql.toString());
		log.fine("InvSQL=" + sql.toString());
		try {
			PreparedStatement pstmt = DB.prepareStatement(sql.toString(), null);
			ResultSet rs = pstmt.executeQuery();
			while (rs.next()) {
				if (rs.getBigDecimal(1) != null)
					qty = rs.getBigDecimal(1);

			}
			rs.close();
			pstmt.close();
		} catch (SQLException e) {
			log.log(Level.SEVERE, sql.toString(), e);
		}
		return qty;

	}

	private void cmd_selection(Object source) {

		// log.log(Level.SEVERE, "not found - " + source);
	} // cmd_selection

	/**
	 * Is Selection Selected
	 * 
	 * @param source CheckBox or RadioButton
	 * @return true if selected
	 */

	private boolean isSelectionSelected(Object source) {
		boolean retValue = false;

		if (source instanceof Checkbox)
			retValue = ((Checkbox) source).isChecked();
		else if (source instanceof Radio)
			retValue = ((Radio) source).isChecked();
		else
			log.log(Level.SEVERE, "Not valid - " + source);

		return retValue;
	}

	/**************************************************************************
	 * Property Listener
	 * 
	 * @param e event
	 * 
	 */

	public void valueChange(ValueChangeEvent e) {

	} // vetoableChange

	/**************************************************************************
	 * Lock User Interface. Called from the Worker before processing
	 * 
	 * @param pi process info
	 */
	public void lockUI() {
		Clients.showBusy("Processing...");
	} // lockUI

	/**
	 * Unlock User Interface. Called from the Worker when processing is done
	 * 
	 * @param pi result of execute ASync call
	 */
	public void unlockUI() {
		Clients.showBusy(null);
	} // unlockUI

	/**
	 * Check if the accounting period is opened/closed
	 * 
	 */
	private String isPeriodOpen(Timestamp DateTrx) throws Exception {
		String isPeriodOpen = "";
		// Timestamp DateTrx = (Timestamp)invDateField.getValue();
		if (!MPeriod.isOpen(Env.getCtx(), DateTrx, MDocType.DOCBASETYPE_MaterialMovement)) {
			isPeriodOpen = "Error : PeriodClosed ";
		}
		return isPeriodOpen;
	}

	private boolean isIntegerValue(BigDecimal bd) {
		boolean ret;

		try {
			bd.toBigIntegerExact();
			ret = true;
		} catch (ArithmeticException ex) {
			ret = false;
		}
		return ret;
	}

	/*
	 * @date 17 June 09
	 */
	public int getStatusID() {
		return statusID;
	}

	/*
	 * @date 17 June 09
	 */
	public void setStatusID(int status_id) {
		statusID = status_id;
	}

	/**
	 * Set Trx
	 * 
	 * @param trxName transaction
	 */
	public void set_TrxName(String trxName) {
		m_trxName = trxName;
	} // setTrx

	/**
	 * Get Trx
	 * 
	 * @return transaction
	 */
	public String get_TrxName() {
		return m_trxName;
	} // getTrx

	public void setOrgID(int org_id) {
		orgID = org_id;
	}

	public ArrayList getList() {
		return dataList; // lineMap;
	}

	private Groupbox grpTotal = new Groupbox();
	Panel TotalListPanel = new Panel();

	Grid TotalLayout = new Grid();
	Rows TotalRows = TotalLayout.newRows();
	Row TotalRow = null;
	BigDecimal totalAmt = Env.ZERO;
	BigDecimal totalCrAmt = Env.ZERO;
	BigDecimal totalDrAmt = Env.ZERO;
	BigDecimal tamtl = Env.ZERO;
	BigDecimal vatamtl = Env.ZERO;
	BigDecimal tvatamtl = Env.ZERO;

	private Label TotalLabel = new Label("Total");
	private Label TotalField = new Label();
	private Label TotalvatField = new Label();
	private Label TotaltvatField = new Label();
	private Label TotalDrField = new Label();
	private Label TotalCrField = new Label();
	// ===============================================

	private void addtotalpanel() {
		// grpTotal.setVisible(false);
		if (TotalRows != null) {
			TotalRows.getChildren().clear();
		}
		if (TotalRow != null) {
			TotalRow.getChildren().clear();
		}
		if (TotalListPanel != null) {
			TotalListPanel.getChildren().clear();
		}
		grpTotal.getChildren().clear();
		grpTotal.appendChild(TotalListPanel);
		TotalListPanel.appendChild(TotalLayout);
		TotalRow = TotalRows.newRow();
		TotalLabel.setStyle("font-weight: bold");
		TotalRow.appendCellChild(TotalLabel.rightAlign(), 13);
		// TotalRow.appendCellChild(TotalDrField.rightAlign(), 2);
		/// TotalRow.appendCellChild(TotalCrField.rightAlign(), 2);
		TotalRow.appendCellChild(TotalField.rightAlign(), 1);
		// TotalRow.appendCellChild(TotalvatField.rightAlign(), 1);
		// TotalRow.appendCellChild(TotaltvatField.rightAlign(), 1);
		TotalField.setStyle("font-weight: bold");
		TotalvatField.setStyle("font-weight:bold;");
		TotaltvatField.setStyle("font-weight:bold;");

		TotalField.setValue("" + df.format(totalAmt));
	}
}
