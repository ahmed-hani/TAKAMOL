//
// Dynamsoft JavaScript Library for Basic Initiation of Dynamic Web TWAIN
// More info on DWT: http://www.dynamsoft.com/Products/WebTWAIN_Overview.aspx
//
// Copyright 2017, Dynamsoft Corporation 
// Author: Dynamsoft Team
// Version: 12.3
//
/// <reference path="dynamsoft.webtwain.initiate.js" />
var Dynamsoft = Dynamsoft || { WebTwainEnv: {} };


Dynamsoft.WebTwainEnv.AutoLoad = true;
///
//alert([window.innerWidth, window.innerHeight]);
//Dynamsoft.WebTwainEnv.Containers = [{ContainerId:'dwtcontrolContainer', Width:500, Height:400}];
Dynamsoft.WebTwainEnv.Containers = [{ContainerId:'dwtcontrolContainer', Width:window.innerWidth-88.5, Height:350}];
///
Dynamsoft.WebTwainEnv.ProductKey = '089F93CE494972C84FD9BA867D4EDA89A86679FEF6CB1E01D57C4DBCC23507255BD3C62825C0AB598863BCA05963D4E2C1281147FC6B4201D0D5DFA23DCCDF550EB169CA655DDBED2CCD02A5AFD0543BFD51CE7F8E8429BC8ED32DACDCD51EFD62D042BA8F39F17BAF55E29AB73C8EB63D';
///
Dynamsoft.WebTwainEnv.Trial = false;
///
Dynamsoft.WebTwainEnv.ActiveXInstallWithCAB = false;
///
// Dynamsoft.WebTwainEnv.ResourcesPath = 'Resources';

/// All callbacks are defined in the dynamsoft.webtwain.install.js file, you can customize them.

// Dynamsoft.WebTwainEnv.RegisterEvent('OnWebTwainReady', function(){
// 		// webtwain has been inited
// });

