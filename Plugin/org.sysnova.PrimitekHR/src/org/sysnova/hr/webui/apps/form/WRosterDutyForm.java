package org.sysnova.hr.webui.apps.form;

import java.math.BigDecimal;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Date;
import java.util.HashMap;
import java.util.Iterator;
import java.util.Properties;
import java.util.Set;
import java.util.TreeMap;
import java.util.Vector;
import java.util.concurrent.TimeUnit;
import java.util.logging.Level;
import org.adempiere.webui.component.Checkbox;
import org.adempiere.webui.component.Combobox;
import org.adempiere.webui.component.ConfirmPanel;
import org.adempiere.webui.component.Grid;
import org.adempiere.webui.component.Label;
import org.adempiere.webui.component.ListItem;
import org.adempiere.webui.component.Listbox;
import org.adempiere.webui.component.Panel;
import org.adempiere.webui.component.Row;
import org.adempiere.webui.component.Rows;
import org.adempiere.webui.component.Textbox;
import org.adempiere.webui.component.VerticalBox;
import org.adempiere.webui.editor.WChosenboxListEditor;
import org.adempiere.webui.editor.WDateEditor;
import org.adempiere.webui.editor.WEditor;
import org.adempiere.webui.editor.WTableDirEditor;
import org.adempiere.webui.event.ValueChangeEvent;
import org.adempiere.webui.event.ValueChangeListener;
import org.adempiere.webui.panel.ADForm;
import org.adempiere.webui.panel.CustomForm;
import org.adempiere.webui.panel.IFormController;
import org.adempiere.webui.session.SessionManager;
import org.adempiere.webui.util.ZKUpdateUtil;
import org.adempiere.webui.window.FDialog;
import org.compiere.model.GridField;
import org.compiere.model.MDocType;
import org.compiere.model.MLookup;
import org.compiere.model.MLookupFactory;
import org.compiere.model.MPeriod;
import org.compiere.model.MProduct;
//import org.eevolution.model.X_T_HR_Roster;
//import org.sysnova.webui.factory.RosterDutyForm;
import org.compiere.util.CLogger;
import org.compiere.util.DB;
import org.compiere.util.DisplayType;
import org.compiere.util.Env;
import org.compiere.util.KeyNamePair;
import org.compiere.util.Msg;
import org.compiere.util.Trx;
import org.sysnova.general.model.GeneralQueryCode;
import org.sysnova.hr.model.MHREmployee;
import org.sysnova.hr.model.X_T_HR_Roster;
import org.zkoss.zk.ui.HtmlNativeComponent;
import org.zkoss.zk.ui.event.Event;
import org.zkoss.zk.ui.event.EventListener;
import org.zkoss.zk.ui.event.Events;
import org.zkoss.zul.Caption;
import org.zkoss.zul.Groupbox;
import org.zkoss.zul.Hbox;
import org.zkoss.zul.Radio;
import org.zkoss.zul.Radiogroup;
import java.util.Map;

import org.adempiere.exceptions.DBException;
import org.adempiere.util.Callback;

/*
 * 
 * @version v 1.0.0 2016/07/15 
 * @Author - Asif Anwar
 * Updated by shyamal 
 */
public class WRosterDutyForm extends CustomViewFormFactory
		implements IFormController, EventListener<Event>, ValueChangeListener {
	private CustomForm form = new CustomForm();
	int m_WindowNo = form.getWindowNo();

	private static final long serialVersionUID = 1L;
	/** Optional Transaction */
	private String m_trxName = null;

	/** Product to create BOMs from */
	private MProduct m_product;

	/** BOM Qty */
	private BigDecimal m_qty = Env.ONE;

	/** Logger */
	private static CLogger log = CLogger.getCLogger(WRosterDutyForm.class);

	/** List of all selectors */
	private ArrayList m_selectionList = new ArrayList();

	/** List of all quantities */
	private ArrayList<Textbox> m_qtyList = new ArrayList<Textbox>();

	/** List of all products */
	private ArrayList<Integer> m_productList = new ArrayList<Integer>();

	/** Alternative Group Lists */
	private HashMap<String, Radiogroup> m_buttonGroups = new HashMap<String, Radiogroup>();

	private ConfirmPanel confirmPanel = new ConfirmPanel(true);

	private VerticalBox selectionPanel = new VerticalBox();
	private Listbox productField = new Listbox();
	private Textbox productQty = new Textbox();

	private Label orgLabel = new Label();
	private WTableDirEditor orgField;
	private Label deptLabel = new Label();
	private WTableDirEditor deptField;

	private Groupbox grpSelectionPanel = new Groupbox();
	private Groupbox grpSelectProd = new Groupbox();

	Properties ctx = Env.getCtx();
	GridField m_gridField = null;

	private Label dateLabelFrom = new Label();
	private Label dateLabelTo = new Label();
	private WDateEditor dateFieldFrom = new WDateEditor();
	private WDateEditor dateFieldTo = new WDateEditor();

	Panel parameterPanel = new Panel();
	private int AD_Org_ID = Env.getAD_Org_ID(Env.getCtx());
	private int HR_Department_ID = 0;
	private Timestamp dateFrom = null;
	private Timestamp dateTo = null;

	Grid productLayout = new Grid();
	Rows productRows = productLayout.newRows();
	Row productRow = null;
	Row productColRow = null;
	Panel productListPanel = new Panel();
	private String info = "";
	int M_Production_ID = 0;
	HashMap givenProductList_hm = new HashMap();
	int statusID = 0;
	boolean isSave = false;
	boolean isEntered = false;
	String versionNo = "v 1.4.1 2010/12/21";
	HashMap totalQtyMap = new HashMap();
	private Combobox shift = new Combobox();
	private String m_Shift = null;
	ArrayList data = new ArrayList();
	TreeMap<Integer, Vector> selections = new TreeMap<Integer, Vector>();
	TreeMap<Integer, Vector> productMap = new TreeMap<Integer, Vector>();
	private boolean m_selectionActive = true;
	int orgID = 0;

	Groupbox employeeDisplayGroupBox = new Groupbox();

	private Grid productgrid = new Grid();
	private Label SN = new Label();
	private Label PVALUE = new Label();
	private Label doclabel = new Label();
	private Label ODRQTY = new Label();
	private Label CNL = new Label();
	private Label empIDLabel = new Label();
	private Label empValueLabel = new Label();
	private Label empNameLabel = new Label();
	private Label dateFromLabel = new Label();
	private Label dateToLabel = new Label();

	private Label day1Label = new Label();
	private Label day2Label = new Label();
	private Label day3Label = new Label();
	private Label day4Label = new Label();
	private Label day5Label = new Label();
	private Label day6Label = new Label();
	private Label day7Label = new Label();

	Rows prows = productgrid.newRows();
	Row topRow = null;
	Panel allProductPanel = new Panel();

	ArrayList productList = new ArrayList();
	private Listbox shiftListBox = new Listbox();
	HashMap map = new HashMap();

	//
	HashMap empselectWiseMap = new HashMap();
	long totalDays = 0;
	KeyNamePair[] shiftkeyNamePair = null;
	Panel HeaderPanel = new Panel();
	Grid entryPanelLayout = new Grid();
	Rows productRows1 = entryPanelLayout.newRows();
	Row productColRow1 = null;
	//
	private Label subdeptLabel = new Label("Sub-Department");
	private WTableDirEditor subdeptField;
	private Label locLabel = new Label("Location");
	private WTableDirEditor locField;
	int loc_ID = 0;
	int loginUser_ID = 0;

	private Label BPartnerLabel = new Label("Employee");
	WTableDirEditor empSearchField = null;
	int bp_ID = 0;
	int emp_ID = 0;
	int shift_ID = 0;
	int HR_Department_Parent_ID = 0;
	private Checkbox allselectField = new Checkbox();
	//

	public WRosterDutyForm() {
		log.info("");
		try {
			Env.setContext(Env.getCtx(), m_WindowNo, "", "");
			confirmPanel = new ConfirmPanel(true);
			dynParameter();
			createSelectionPanel();
			createMainPanel();
			confirmPanel.addActionListener(Events.ON_CLICK, this);
		} catch (Exception e) {
			log.log(Level.SEVERE, "", e);
		}
	}

	/**
	 * Dispose
	 */
	public void dispose() {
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
	}

	/**
	 * Initialize Parameter fields
	 * 
	 * @throws Exception if Lookups cannot be initialized
	 */
	MLookup shiftL = null;
	GeneralQueryCode gq = null;

	private void dynParameter() throws Exception {
		Properties ctx = Env.getCtx();
		loginUser_ID = Env.getAD_User_ID(Env.getCtx());
		gq = new GeneralQueryCode();
		int AD_Column_ID = 0;
		//
		MLookup orgLookup = MLookupFactory.get(ctx, m_WindowNo, 0, 3660, DisplayType.TableDir);
		orgField = new WTableDirEditor(orgLookup, "AD_Org_ID", "", false, false, true);
		orgField.addValueChangeListener(this);
		//
		String sqlColumnID = "select AD_Column_ID from ad_column where columnname='HR_Department_ID' "
				+ " and ad_table_id=(select ad_table_id from ad_table where tablename='HR_Department')";
		AD_Column_ID = DB.getSQLValue(null, sqlColumnID);
		//
		String ValidationCode = " HR_Department.HR_Department_ID in"
				+ "  (select HR_Department_Parent_ID from HR_Department hd where hd.HR_Department_Parent_ID >0  )"
				+ " or coalesce(HR_Department.HR_Department_Parent_ID,0) = 0 ";
		MLookup pDeptLookup = MLookupFactory.get(Env.getCtx(), m_WindowNo, AD_Column_ID, DisplayType.Table,
				Env.getLanguage(Env.getCtx()), "HR_Department_ID", 0, false, ValidationCode);
		deptField = new WTableDirEditor("HR_Department_ID", false, false, true, pDeptLookup);
		deptField.addValueChangeListener(this);
		deptField.actionRefresh();
		//
		ValidationCode = " HR_Department.HR_Department_Parent_ID = @HR_Department_Parent_ID@ ";
		Env.setContext(Env.getCtx(), m_WindowNo, "HR_Department_Parent_ID", 0);
		MLookup sDeptLookup = MLookupFactory.get(Env.getCtx(), m_WindowNo, AD_Column_ID, DisplayType.Table,
				Env.getLanguage(Env.getCtx()), "HR_Department_ID", 0, false, ValidationCode);
		subdeptField = new WTableDirEditor("HR_Department_ID", false, false, true, sDeptLookup);
		subdeptField.addValueChangeListener(this);
		subdeptField.actionRefresh();
		//

		AD_Column_ID = gq.getColumnID("C_ElementValue", "C_ElementValue_ID");
		ValidationCode = " C_ElementValue.isactive ='Y' " + " and C_ElementValue.C_ElementValue_ID in ("
				+ getLocationSql() + ")" + "";
		MLookup locL = MLookupFactory.get(Env.getCtx(), m_WindowNo, AD_Column_ID, DisplayType.Table,
				Env.getLanguage(Env.getCtx()), "User2_ID", 137, false, ValidationCode);
		locField = new WTableDirEditor("User2_ID", false, false, true, locL);
		locField.addValueChangeListener(this);
		//
		ValidationCode = " HR_Employee.isActive='Y' ";
		AD_Column_ID = gq.getColumnID("HR_Employee", "HR_Employee_ID");
		MLookup bpLookUp = MLookupFactory.get(Env.getCtx(), m_WindowNo, AD_Column_ID, DisplayType.Table,
				Env.getLanguage(Env.getCtx()), "HR_Employee_ID", 0, false, ValidationCode);
		empSearchField = new WTableDirEditor("HR_Employee_ID", true, false, true, bpLookUp);
		empSearchField.addValueChangeListener(this);

		// Date set to Login Date
		dateLabelFrom.setText(Msg.getMsg(Env.getCtx(), "Date From"));
		dateLabelTo.setText(Msg.getMsg(Env.getCtx(), "Date To"));

		dateFieldFrom = new WDateEditor("dateFrom", true, false, true, null);
		dateFieldFrom.addValueChangeListener(this);

		dateFieldTo = new WDateEditor("dateTo", true, false, true, null);
		dateFieldTo.addValueChangeListener(this);

		for (int i = 0; i < orgLookup.getSize(); i++) {
			Object obj = orgLookup.getElementAt(i);
			if (obj instanceof KeyNamePair) {
				KeyNamePair lookupKNPair = (KeyNamePair) obj;
				int y = lookupKNPair.getKey();
				// AD_Org_ID=lookupKNPair.getKey();
			}
		}
		//

		AD_Column_ID = gq.getColumnID("T_HR_Shift", "T_HR_Shift_ID");
		shiftL = MLookupFactory.get(Env.getCtx(), m_WindowNo, AD_Column_ID, DisplayType.Table,
				Env.getLanguage(Env.getCtx()), "T_HR_Shift_ID", 0, false, "");

	} // dynParameter

	/**************************************************************************
	 * Create Selection Panel
	 * 
	 * @param order
	 * @param invoice
	 * @param project
	 */

	private void createSelectionPanel() {
		orgLabel.setValue("Organization");
		orgLabel.setTooltiptext(versionNo); // 04 Aug 09
		deptLabel.setValue("Department");

		Caption caption = new Caption("Location Selection");
		Rows rows = null;
		Row row1 = null;
		Grid parameterLayout = new Grid();

		grpSelectionPanel.appendChild(parameterPanel);
		parameterPanel.setVisible(true);
		parameterLayout.setHeight("100%");

		parameterPanel.appendChild(parameterLayout);
		parameterLayout.setVisible(true);
		rows = parameterLayout.newRows();

		// org
		if (AD_Org_ID > 0) {
			orgField.setReadWrite(false);
			orgField.setValue(AD_Org_ID);
			shiftkeyNamePair = getShifts();
		}

		row1 = rows.newRow();
		row1.appendCellChild(orgLabel, 1);
		orgLabel.setStyle("font-weight: bold;");
		row1.appendCellChild(orgField.getComponent(), 3);
		ZKUpdateUtil.setWidth(orgField.getComponent(), "100%");
		
		Label t = new Label("Date Range");
		row1.appendCellChild(t, 1);
		t.setStyle("font-weight: bold;");
		Hbox hbox = new Hbox();
		hbox.appendChild(dateFieldFrom.getComponent());
		hbox.appendChild(dateFieldTo.getComponent());
		row1.appendCellChild(hbox, 3);

		// dept
		row1.appendCellChild(deptLabel, 1);
		deptLabel.setStyle("font-weight: bold;");
		row1.appendCellChild(deptField.getComponent(), 3);
		ZKUpdateUtil.setWidth(deptField.getComponent(), "100%");

		row1.appendCellChild(subdeptLabel, 1);
		subdeptLabel.setStyle("font-weight: bold;");
		row1.appendCellChild(subdeptField.getComponent(), 3);
		ZKUpdateUtil.setWidth(subdeptField.getComponent(), "100%");

		row1 = rows.newRow();
		row1.appendCellChild(locLabel, 1);
		locLabel.setStyle("font-weight: bold;");
		row1.appendCellChild(locField.getComponent(), 3);
		ZKUpdateUtil.setWidth(locField.getComponent(), "100%");
		//		
		row1.appendCellChild(BPartnerLabel, 1);
		BPartnerLabel.setStyle("font-weight: bold;");
		row1.appendCellChild(empSearchField.getComponent(), 3);
		ZKUpdateUtil.setWidth(empSearchField.getComponent(), "100%");
		//
		t = new Label("Shift");
		row1.appendCellChild(t, 1);
		t.setStyle("font-weight: bold;");
		shiftListBox.setMold("select");
		shiftListBox.setRows(1);
		row1.appendCellChild(shiftListBox, 3);
		ZKUpdateUtil.setWidth(shiftListBox, "100%");
		for (int i = 0; i < shiftkeyNamePair.length; i++) {
			shiftListBox.appendItem(shiftkeyNamePair[i].getName(), shiftkeyNamePair[i]);
		}
		shiftListBox.addActionListener(this);
		//	
		confirmPanel.setEnabled("Ok", false);
	}

	/**************************************************************************
	 * Create Main Panel. Called when changing Product
	 */
	HtmlNativeComponent style = null;

	private void createMainPanel() {
		log.config(": " + m_product);
		// System.out.println("...createmainpanel()...");
		form.getChildren().clear();
		m_selectionList.clear();
		m_productList.clear();
		m_qtyList.clear();
		m_buttonGroups.clear();
		totalQtyMap.clear();
		givenProductList_hm.clear();

		getParameterArrayList.clear();

		grpSelectionPanel.setStyle("width:98%; left:0%; top:0%; background:#ccffff;overflow:auto;");
		form.appendChild(grpSelectionPanel);

		grpSelectProd.setStyle("height:70%; width:100%;  position:absolute;  overflow:auto");
		form.appendChild(grpSelectProd);

		style = new HtmlNativeComponent("style");
		style.setPrologContent(
				".no-border-groupbox .z-groupbox-header, .no-border-groupbox .z-groupbox-content {width: 200% !important;}");
		grpSelectProd.setSclass("no-border-groupbox");
		form.appendChild(style);

		confirmPanel.setStyle("width:98%;position:absolute; left:0%;top:93%; overflow:auto");
		form.appendChild(confirmPanel);

		form.setBorder("normal");

		Caption title = new Caption("Select Employee");

		grpSelectProd.getChildren().clear();
		grpSelectProd.appendChild(title);

		enableOK();
	}

	private void enableOK() {
		confirmPanel.setEnabled("Ok", true);
	}

	/**************************************************************************
	 * Action Listener
	 * 
	 * @param e event
	 */
	public void onEvent(Event e) throws Exception {
		log.config(e.getName());
		Object source = e.getTarget();
		
		if (source instanceof Checkbox) {
			if(source == allselectField ) {
				for (int i = 0; i < m_selectionList.size(); i++) {
					Checkbox cb = (Checkbox) m_selectionList.get(i);
					cb.setSelected(isSelectionSelected(source));
				}
			}
			updateSelectedRecord();
			confirmPanel.setEnabled("Ok", true);
		}
		else if (source == shiftListBox) {
			shift_ID = 0;
			ListItem listItembankAcc = shiftListBox.getSelectedItem();
			Object bankAccFieldvalue = null;
			KeyNamePair bankAccFieldvalueKeyNamePair = null;
			shift_ID = 0;

			if (listItembankAcc != null) {
				bankAccFieldvalueKeyNamePair = (KeyNamePair) listItembankAcc.getValue();
				bankAccFieldvalue = bankAccFieldvalueKeyNamePair.getKey();
				shift_ID = Integer.valueOf(bankAccFieldvalue + "").intValue();
			}
			//
			updateSelectedRecord();
			
		} else if (confirmPanel.getButton("Ok").equals(e.getTarget())) {
			isCheck();
		}
	}

	private void updateSelectedRecord() {
		if(shift_ID > 0) {
			boolean isselected = false;
			for (int i = 0; i < m_selectionList.size(); i++) {
				if (isSelectionSelected(m_selectionList.get(i))) {
					isselected = true;
	 				int HR_emp_ID = (Integer) allEmployeesArrayList.get(i);
					if (empselectWiseMap.containsKey(HR_emp_ID)) {
						ArrayList selectedShiftPerDateList = (ArrayList) empselectWiseMap.get(HR_emp_ID);
						for (int k = 0; k < selectedShiftPerDateList.size(); k++) {
							Vector empEachShift = (Vector) selectedShiftPerDateList.get(k);
							Listbox pp = (Listbox) empEachShift.get(1);
							
							for (int ii = 0; ii < pp.getItemCount(); ii++) {
								ListItem listitem = pp.getItemAtIndex(ii);
								KeyNamePair compare = (KeyNamePair) listitem.getValue();

								if (compare.getKey() == shift_ID) {
									pp.setSelectedIndex(ii);
									break;
								}
							}
						}
					}
				}
			}
			//
			
			if(!isselected) {
				FDialog.error(m_WindowNo, form, "Error", "No record has been selected.Please click on Cancel to exit.");
				return;
			}
		}
		
		
	}

	void isCheck() throws Exception {
		Boolean isEntered = false;
		for (int i = 0; i < m_selectionList.size(); i++) {

			if (isSelectionSelected(m_selectionList.get(i))) {
				isEntered = true;
			}
		}
		if (isEntered == false) {
			FDialog.error(m_WindowNo, form, "Error", "No record has been selected.Please click on Cancel to exit.");
			return;
		}
		//
		try {
			FDialog.ask(m_WindowNo, form, "", "Do u want to save?", new Callback<Boolean>() {

				@Override
				public void onCallback(Boolean result) {
					if (result) {
						try {
							cmd_save();
						} catch (Exception e) {
							return;
						}
					} else {
						return;
					}
				}
			});
		} catch (Exception e) {

		}
	}

	Trx trx = null;
	String trxName = "RosterDuty";

	private void cmd_save() throws Exception {

		try {
			boolean isCommit = true;

			trx = Trx.get(Trx.createTrxName(trxName), true);
			trx.start();

			if (trx.isActive()) {
				set_TrxName(trx.getTrxName());
			} else { // Transaction is not active
				info = info + "<font color=red>Error :Transaction: " + get_TrxName()
						+ " is unable to Active.Please try again after 5 Minutes.</font>";
				if (trx != null) {
					trx.close();
					set_TrxName(null);
				}
				FDialog.info(m_WindowNo, form, info + "<br>" + "Data Not Save");
				return;
			}

			if (trx.isActive()) {
				set_TrxName(trx.getTrxName());

				int shiftID = 0;
				for (int i = 0; i < m_selectionList.size(); i++) {
					if (isSelectionSelected(m_selectionList.get(i))) {

						int HR_emp_ID = (Integer) allEmployeesArrayList.get(i);

						int RosterID = 0;
						int record_ID = 0;

						if (empselectWiseMap.containsKey(HR_emp_ID)) {
							ArrayList selectedShiftPerDateList = (ArrayList) empselectWiseMap.get(HR_emp_ID);

							for (int k = 0; k < selectedShiftPerDateList.size(); k++) {
								shiftID = 0;
								Vector empEachShift = (Vector) selectedShiftPerDateList.get(k);
								RosterID = (Integer) empEachShift.get(0);
								Listbox pp = (Listbox) empEachShift.get(1);

								if (RosterID <= 0)
									RosterID = 0;
								//
								day.setTime(dateFrom);
								day.add(Calendar.DATE, k);
								date = day.getTime();
								myDateFormat = new SimpleDateFormat("yyyy-MM-dd hh:mm:ss");
								String d = myDateFormat.format(date);
								Timestamp date = Timestamp.valueOf(d);
								String day = myDateFormat.format(date);
								//
								ListItem listitemProduct = pp.getSelectedItem();
								Object productFieldvalue = null;
								KeyNamePair productFieldKeyNamePair = null;
								if (listitemProduct != null) {
									productFieldKeyNamePair = (KeyNamePair) listitemProduct.getValue();
									productFieldvalue = productFieldKeyNamePair.getKey();
									shiftID = Integer.valueOf(productFieldvalue + "").intValue();
								}

								X_T_HR_Roster hrRoster = new X_T_HR_Roster(Env.getCtx(), RosterID, get_TrxName());
								if (RosterID == 0) {
									hrRoster.setDate1(date);
								}
								hrRoster.setHR_Employee_ID(HR_emp_ID);
								hrRoster.setT_HR_Shift_ID(shiftID);

								boolean isSave = hrRoster.save();
								if (!isSave) {
									isCommit = false;
									info = info + "Roster is not saved !! date -" + date;
								}
								//
							}
						}
					}
				}
				//
				if (isCommit == true) {
					trx.commit();
					FDialog.info(m_WindowNo, form, "info", "Record Saved Successfully");
					reloadData();
				} else {
					isSave = false;
					isCommit = false;
					info = info + "Error. Rolled Back ";
					try {
						trx.rollback();
					} catch (Exception e1) {
						System.out.println("trx Rollback Excep" + e1.getMessage());
						FDialog.info(m_WindowNo, form, "info", info + e1.getMessage());
					}
					FDialog.info(m_WindowNo, form, "info", info);
				}
			} else { // Transaction is not active

				isCommit = false;
				info = info + "Error. Rolled Back ";

				try {
					trx.rollback();
				} catch (Exception e1) {
					System.out.println("Excep111" + e1.getMessage());
				}
				isSave = false;
				info = info + "<font color=red>Error :Transaction: " + get_TrxName()
						+ " is unable to Active.Please try again.</font>";
			}
		} catch (Exception e) {
			info = "<font color=red>Error :Not Saved.Plese Give entry Again.</font>";
			isSave = false;
			System.out.println("Excep" + e.getMessage());
			try {
				trx.rollback();
			} catch (Exception e1) {
				System.out.println("trx1 Rollback Excep" + e1.getMessage());
			}
			System.out.println("Transaction has rollbacked");
			FDialog.info(m_WindowNo, form, "info", info + e.getMessage());
		} finally {
			if (trx != null) {
				trx.close();
				set_TrxName(null);
			}
		}
	}

	private boolean entryOfRoster(int record_ID, Timestamp date, int HR_emp_ID, Listbox pp, boolean isDelete,
			String day) {

		if (isDelete) {
			String sql = "DELETE FROM  T_HR_Roster  Where hr_employee_id = " + HR_emp_ID + " And  date1::date = '" + day
					+ "'::date  ";
			int no = DB.executeUpdateEx(sql, get_TrxName());
			if (no <= 0) {
				info = info + "Roster not deleted. !!";
				return false;
			}
		}
		//
		int shiftID = 0;
		Set set = pp.getSelectedItems();
		Iterator iter = set.iterator();
		int x = 0;
		while (iter.hasNext()) {
			shiftID = 0;
			ListItem listitemProduct = (ListItem) iter.next();
			Object productFieldvalue = null;
			KeyNamePair productFieldKeyNamePair = null;
			if (listitemProduct != null) {
				productFieldKeyNamePair = (KeyNamePair) listitemProduct.getValue();
				productFieldvalue = productFieldKeyNamePair.getKey();
				shiftID = Integer.valueOf(productFieldvalue + "").intValue();
				if (shiftID > 0) {
					{
						X_T_HR_Roster hrRoster = new X_T_HR_Roster(Env.getCtx(), record_ID, get_TrxName());
						if (record_ID == 0) {
							hrRoster.setDate1(date);
						}
						hrRoster.setHR_Employee_ID(HR_emp_ID);
						hrRoster.setT_HR_Shift_ID(shiftID);

						boolean isSave = hrRoster.save();
						if (!isSave)
							return isSave;
					}
				}
			}
		}
		return true;
	}

	private void reloadData() {
		showAllData();
		
		shift_ID = 0;
		shiftListBox.setValue(null);
	}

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
	} // isSelected

	/**************************************************************************
	 * Property Listener
	 * 
	 * @param e event
	 */
	int totCnt = 0;

	private void displayProduct() {

		grpSelectProd.getChildren().clear();

		if (prows != null)
			prows.getChildren().clear();
		if (topRow != null)
			topRow.getChildren().clear();

		if (productColRow1 != null) {
			productColRow1.getChildren().clear();
		}
		if (productRows1 != null) {
			productRows1.getChildren().clear();
		}

		allProductPanel.getChildren().clear();

		grpSelectProd.appendChild(allProductPanel);
		grpSelectProd.appendChild(HeaderPanel);
		allProductPanel.appendChild(productgrid);
		HeaderPanel.appendChild(entryPanelLayout);

		grpSelectProd.setStyle("height:65%;overflow-y: hidden;overflow-x: scroll;position:absolute;width:100%;");
		HeaderPanel.setStyle("height:10%; width:200%;position:absolute;");
		allProductPanel.setStyle("top:11%;height:81%; width:200%;overflow-y:scroll;position:absolute;");

		clearListData();
		employeeDisplayPanel();

		productList = getParameterArrayList;
		for (int i = 0; i < productList.size(); i++) {
			ArrayList productLine1 = (ArrayList) productList.get(i);
			employeeDisplay(productLine1);
		}

		if (totCnt > 16) {
			style.setPrologContent(
					".no-border-groupbox .z-groupbox-header, .no-border-groupbox .z-groupbox-content {width: 200% !important;}");
			grpSelectProd.setStyle("height:65%;overflow-y: hidden;overflow-x: scroll;position:absolute;width:100%;");
			HeaderPanel.setStyle("height:10%; width:200%;position:absolute;");
			allProductPanel.setStyle("top:11%;height:81%; width:200%;overflow-y:scroll;position:absolute;");

		} else {
			int no = 100; // 100/totCnt
			grpSelectProd.setStyle("height:65%;overflow-y: hidden;overflow-x: scroll;position:absolute;width:100%;");
			HeaderPanel.setStyle("height:10%; width:" + no + "%;position:absolute;");
			allProductPanel.setStyle("top:11%;height:81%; width:" + no + "%;overflow-y:scroll;position:absolute;");
			style.setPrologContent(
					".no-border-groupbox .z-groupbox-header, .no-border-groupbox .z-groupbox-content {width: 100% !important;}");
		}
	}

	private void clearListData() {
		allEmployeesArrayList.clear();
		empselectWiseMap.clear();
		m_selectionList.clear();
	}

	private void employeeDisplayPanel() {
		CNL.setValue("Select");

		empNameLabel.setValue("Employee Name");
		empValueLabel.setValue("Employee ID");

		productColRow1 = productRows1.newRow();

		allselectField.setSelected(false);
		allselectField.addActionListener(this);
		allselectField.setLabel("Select All");
		productColRow1.appendCellChild(allselectField, 1);
		allselectField.setStyle("font-weight: bold;color:#666699");

		productColRow1.appendCellChild(empNameLabel, 1);
		empNameLabel.setStyle("font-weight: bold;color:#666699");

		productColRow1.appendCellChild(empValueLabel, 1);
		empValueLabel.setStyle("font-weight: bold;color:#666699");

		// show data by date range
		myDateFormat = new SimpleDateFormat("dd-MMM-yyyy");
		Timestamp currentDate = null;
		ArrayList dateLabelList = new ArrayList();
		dayString = "";

		for (int i = 0; i < totalDays; i++) {
			day.setTime(dateFrom);
			day.add(Calendar.DATE, i);
			currentDate = new Timestamp(day.getTimeInMillis());
			dayString = myDateFormat.format(currentDate);

			Label t = new Label(dayString);
			productColRow1.appendCellChild(t, 1);
			t.setStyle("font-weight: bold;color:#666699");
			dateLabelList.add(t);
		}
		//
	}

	ArrayList allRowsArrayList = new ArrayList();
	ArrayList allEmployeesArrayList = new ArrayList();
	int empSeq = -1;

	int rosterID = 0;
	int exists_shiftRec_ID = 0;

	private void employeeDisplay(ArrayList productLine) {

		rosterID = 0;
		exists_shiftRec_ID = 0;

		topRow = prows.newRow();

		Checkbox cb = new Checkbox();
		cb.setSelected(false);
		cb.setEnabled(true);
		cb.addActionListener(this);
		m_selectionList.add(cb);
		topRow.appendCellChild(cb, 1);

		int empID = (Integer) (productLine.get(0));
		MHREmployee emp = new MHREmployee(Env.getCtx(), empID, get_TrxName());
		String empName = String.valueOf(productLine.get(1));
		String empValue = String.valueOf(productLine.get(2));

		topRow.appendCellChild(new Label(empName), 1);
		topRow.appendCellChild(new Label(empValue), 1);

		Timestamp currentDate = null;
		myDateFormat = new SimpleDateFormat("yyyy-MM-dd hh:mm:ss");
		ArrayList listBoxSlctList = new ArrayList();
		totCnt = 0;

		empSeq = -1;

		for (int ii = 0; ii < totalDays; ii++) {

			day.setTime(dateFrom);
			day.add(Calendar.DATE, ii);
			date = day.getTime();
			String d = myDateFormat.format(date);
			//

			getexistingRosterID(empID, d);
			//
			Listbox shiftListBox = new Listbox();
			shiftListBox.setMold("select");
			shiftListBox.setRows(1);
			topRow.appendCellChild(shiftListBox, 1);
			ZKUpdateUtil.setWidth(shiftListBox, "100%");
			for (int i = 0; i < shiftkeyNamePair.length; i++) {
				shiftListBox.appendItem(shiftkeyNamePair[i].getName(), shiftkeyNamePair[i]);

				if (exists_shiftRec_ID > 0 && exists_shiftRec_ID == shiftkeyNamePair[i].getKey()) {
					shiftListBox.setSelectedIndex(i);
				}

				if (emp.getT_HR_Shift_ID() > 0 && (emp.getT_HR_Shift_ID() == shiftkeyNamePair[i].getKey())) {
					empSeq = i;
				}
			}
			//
			if (exists_shiftRec_ID <= 0 && emp.getT_HR_Shift_ID() > 0)
				shiftListBox.setSelectedIndex(empSeq);

			Vector line = new Vector();
			line.add(rosterID);
			line.add(shiftListBox);
			listBoxSlctList.add(line);

			totCnt++;
		}
		empselectWiseMap.put(empID, listBoxSlctList); // all date selected
		allEmployeesArrayList.add(empID);
		//
	}

	private boolean isPeriodOpen() throws Exception {
		Timestamp DateTrx = (Timestamp) dateFieldFrom.getValue();
		if (!MPeriod.isOpen(Env.getCtx(), DateTrx, MDocType.DOCBASETYPE_MaterialProduction)) {
			return false;
		} else
			return true;
	}

	int M_Employee_ID = 0;
	String employeeValue = "";
	String employeeName = "";

	private ArrayList getEmployees() {
		ArrayList parameterArrayList = new ArrayList();
		int AD_Client_ID = Env.getAD_Client_ID(Env.getCtx());
		String sqlExt1 = "";

		if (AD_Org_ID > 0)
			sqlExt1 += " AND e.AD_Org_ID= " + AD_Org_ID + " ";
		if (HR_Department_Parent_ID > 0)
			sqlExt1 += " AND e.hr_department_id= " + HR_Department_Parent_ID + " ";
		if (HR_Department_ID > 0)
			sqlExt1 += " AND e.hr_departmentsub_id= " + HR_Department_ID + " ";
		if (emp_ID > 0)
			sqlExt1 += " AND e.hr_employee_ID= " + emp_ID + " ";
		if (loc_ID > 0)
			sqlExt1 += " AND e.User2_ID = " + loc_ID + " ";

		String sql = " SELECT Distinct e.hr_employee_ID,e.Value as ID, e.name  FROM   hr_employee e "
				+ " WHERE e.isactive = 'Y'" + sqlExt1 + " ";

		sql += " ORDER BY e.value";

		log.fine("InvSQL=" + sql.toString());
		Boolean conf = false;
		try {
			PreparedStatement pstmt = DB.prepareStatement(sql.toString(), null);
			ResultSet rs = pstmt.executeQuery();

			while (rs.next()) {
				parametersList = new ArrayList();
				M_Employee_ID = rs.getInt(1);
				employeeValue = rs.getString(2);
				employeeName = rs.getString(3);
				parametersList.add(M_Employee_ID);
				parametersList.add(employeeName);
				parametersList.add(employeeValue);
				parameterArrayList.add(parametersList);
			}
			rs.close();
			pstmt.close();
		} catch (SQLException e) {
			log.log(Level.SEVERE, sql.toString(), e);
		}
		return parameterArrayList;
	}

	private KeyNamePair[] getShifts() {
		String sql = null;
		sql = " SELECT s.t_hr_shift_id, s.name as shift From t_hr_shift s"
				+ " join ad_org org on(s.ad_org_id=org.ad_org_id) " + " where s.ad_org_id=" + AD_Org_ID
				+ " Order By s.name ";
		/// sql += " Where hr_department_id = "+HR_Department_ID+" ";
		/// sql += "Order By s.name ";
		return DB.getKeyNamePairs(sql, true);
	}

	private void getexistingRosterID(int empID, String day) {

		rosterID = 0;
		exists_shiftRec_ID = 0;

		String sql = null;
		day = day.substring(0, 10);
		sql = " SELECT T_HR_Shift_id,t_hr_roster_ID " + " From t_hr_roster Where hr_employee_id = " + empID
				+ " And trunc(date1) = '" + day + "'  ";

		PreparedStatement pstmt = null;
		ResultSet rs = null;
		try {
			pstmt = DB.prepareStatement(sql, get_TrxName());
			rs = pstmt.executeQuery();
			while (rs.next()) {
				exists_shiftRec_ID = rs.getInt(1);
				rosterID = rs.getInt(2);
			}
		} // try
		catch (SQLException ex) {
			throw new DBException(ex);
		} finally {
			DB.close(rs, pstmt);
			rs = null;
			pstmt = null;
		}
	}

	public ArrayList parametersList = new ArrayList();
	ArrayList getParameterArrayList = new ArrayList();
	ArrayList sevenDaysArrayList = new ArrayList();

	String dateFromString = "";
	String dateToString = "";

	Calendar day = Calendar.getInstance();
//	String dayString = null;
	Calendar day2 = Calendar.getInstance();
	String day2String = null;
	Calendar day3 = Calendar.getInstance();
	String day3String = null;
	Calendar day4 = Calendar.getInstance();
	String day4String = null;
	Calendar day5 = Calendar.getInstance();
	String day5String = null;
	Calendar day6 = Calendar.getInstance();
	String day6String = null;
	Calendar day7 = Calendar.getInstance();
	String day7String = null;

	String dayString = null;
	Date date = null;
	Date date2 = null;
	SimpleDateFormat myDateFormat = null;

	public void valueChange(ValueChangeEvent e) {
		String name = e.getPropertyName();
		Object value = e.getNewValue();
		Object source = e.getSource();

		if (source == orgField) {
			AD_Org_ID = 0;
			if (value != null) {
				AD_Org_ID = Integer.parseInt(("" + value));
			}
			shiftkeyNamePair = getShifts();
		}
		//
		if (source == deptField) {
			HR_Department_Parent_ID = 0;
			if (value != null) {
				HR_Department_Parent_ID = Integer.parseInt(("" + value));
			}

			subdeptField.setValue(null);
			Env.setContext(Env.getCtx(), m_WindowNo, "HR_Department_Parent_ID", HR_Department_Parent_ID);
			HR_Department_ID = 0;
			subdeptField.actionRefresh();
		}
		//
		if (source == subdeptField) {
			HR_Department_ID = 0;
			if (value != null) {
				HR_Department_ID = Integer.parseInt(("" + value));
			}
		}
		//
		if (source == locField) {
			loc_ID = 0;
			if (value != null) {
				loc_ID = Integer.parseInt(("" + value));
			}
		}
		//
		if (source == empSearchField) {
			emp_ID = 0;
			if (value != null) {
				emp_ID = Integer.parseInt(("" + value));
			}		
		}
		//
		if (source == dateFieldTo) {
			if (value != null) {
				dateTo = (Timestamp) dateFieldTo.getValue();
			}

			long diffInMillies = Math.abs(dateTo.getTime() - dateFrom.getTime());
			long diff = TimeUnit.DAYS.convert(diffInMillies, TimeUnit.MILLISECONDS);
			totalDays = diff + 1;
		}
		//
		if (source == dateFieldFrom) {
			if (value != null) {
				dateFrom = (Timestamp) dateFieldFrom.getValue();
			}
		}
		//
		showAllData();

	}

	private void showAllData() {
		createMainPanel();
		getParameterArrayList.clear();
		getParameterArrayList = getEmployees();
		if (getParameterArrayList != null && dateFrom != null && dateTo != null) {
			displayProduct();
		}

	}

	public int getOrgID() {
		return orgID;
	}

	public void setOrgID(int org_id) {
		orgID = org_id;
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

	public ADForm getForm() {
		return form;

	}

	//
	private String getLocationSql() {
		int AD_Client_ID = Env.getAD_Client_ID(Env.getCtx());
		boolean isaccess = false;
		String sql1 = "select User2_ID from T_Location where " + "isactive ='Y' and ad_user_id=" + loginUser_ID
				+ " and ad_org_ID = " + AD_Org_ID;
		PreparedStatement pstmt1 = null;
		ResultSet rs1 = null;
		try {
			pstmt1 = DB.prepareStatement(sql1, null);
			rs1 = pstmt1.executeQuery();
			if (rs1.next()) {
				isaccess = true;
			}
			rs1.close();
			pstmt1.close();
		} catch (SQLException ex) {
			log.log(Level.SEVERE, "getWarehouses", ex);
		} finally {
			DB.close(rs1, pstmt1);
			rs1 = null;
			pstmt1 = null;
		}

		String extq = "";
		if (isaccess) {
			extq = " and C_ElementValue_ID in( select User2_ID  " + "      from  T_Location where  isactive ='Y' "
					+ "and AD_User_ID =    " + loginUser_ID + "" + " and ad_org_ID = " + AD_Org_ID + " ) ";
		}

		String sql = "Select C_ElementValue_ID from C_ElementValue \n" + // value||'-'||
				"where C_ElementValue.IsActive='Y' AND C_ElementValue.IsSummary='N' \n"
				+ "AND C_ElementValue.C_Element_ID IN (SELECT C_Element_ID FROM C_AcctSchema_Element ase "
				+ " WHERE ase.ElementType='U2' AND ase.AD_Client_ID=" + AD_Client_ID + ") " + extq;

		return sql;

	}
}
