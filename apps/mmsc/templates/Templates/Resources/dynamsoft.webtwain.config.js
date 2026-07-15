//
// Dynamsoft JavaScript Library for Basic Initiation of Dynamic Web TWAIN
// More info on DWT: http://www.dynamsoft.com/Products/WebTWAIN_Overview.aspx
//
// Copyright 2015, Dynamsoft Corporation 
// Author: Dynamsoft Team
// Version: 11.2
//
/// <reference path="dynamsoft.webtwain.initiate.js" />
var Dynamsoft = Dynamsoft || { WebTwainEnv: {} };

Dynamsoft.WebTwainEnv.AutoLoad = true;
///
Dynamsoft.WebTwainEnv.Containers = [{ContainerId:'dwtcontrolContainer', Width:270, Height:350}];
///
//Dynamsoft.WebTwainEnv.ProductKey = '8F58268367197428C59E231399858C13CE33338B715429A26F9A5E9CCFBF79687F2CA24D694EB5E012B87502B01DB45310DA769703F32859A0C9D851FDC51AAFB199613006DE122D22DCA5DF4B401BB1B3D876A047B7FDD26FF647D15C6473CF1CF395BE9277CBD7DFB2DF75A9FC09BBAB';
Dynamsoft.WebTwainEnv.ProductKey = '089F93CE494972C84FD9BA867D4EDA89A86679FEF6CB1E01D57C4DBCC23507255BD3C62825C0AB598863BCA05963D4E2C1281147FC6B4201D0D5DFA23DCCDF550EB169CA655DDBED2CCD02A5AFD0543BFD51CE7F8E8429BC8ED32DACDCD51EFD62D042BA8F39F17BAF55E29AB73C8EB63D';
Dynamsoft.WebTwainEnv.Trial = false;
///
Dynamsoft.WebTwainEnv.ActiveXInstallWithCAB = false;
///
Dynamsoft.WebTwainEnv.Debug = false; // only for debugger output
///
Dynamsoft.WebTwainEnv.ResourcesPath = 'apps/ctsc/templates/Templates/Resources';

/// All callbacks are defined in the dynamsoft.webtwain.install.js file, you can customize them.

// Dynamsoft.WebTwainEnv.RegisterEvent('OnWebTwainReady', function(){
// 		// webtwain has been inited
// });

