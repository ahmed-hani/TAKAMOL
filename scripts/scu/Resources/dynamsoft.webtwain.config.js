//
// Dynamsoft JavaScript Library for Basic Initiation of Dynamic Web TWAIN
// More info on DWT: http://www.dynamsoft.com/Products/WebTWAIN_Overview.aspx
//
// Copyright 2016, Dynamsoft Corporation 
// Author: Dynamsoft Team
// Version: 12.1
//
/// <reference path="dynamsoft.webtwain.initiate.js" />
Dynamsoft.WebTwainEnv.ResourcesPath = 'scripts/scu/Resources';

var Dynamsoft = Dynamsoft || { WebTwainEnv: {} };

Dynamsoft.WebTwainEnv.AutoLoad = true;
///
Dynamsoft.WebTwainEnv.Containers = [{ContainerId:'dwtcontrolContainer', Width:285, Height:700}, 
{ContainerId:'dwtcontrolContainerLargeViewer', Width:800, Height:700}];
///
Dynamsoft.WebTwainEnv.ProductKey = 'A8D8E5AD9A80EC7EE1C0C07CC5BAD2E6F20A7FEB1F95939B0B9EB72F82222B0000C9B83AACF1EAD89E98DE0FD41523BA00C9B83AACF1EAD806760EC5BCB4269EF20A7FEB1F95939BA28FBDA7ECF16086F20A7FEB1F95939B864361E4C5F415E3F20A7FEB1F95939B2139E18D1D4F3E8BF20A7FEB1F95939BF42EFDD6EEF2762CF20A7FEB1F95939B1658002AB71439C3F20A7FEB1F95939BA377FA44CB2C38BFF20A7FEB1F95939B35724429C80B8E9FF20A7FEB1F95939B546050CA6DE45BD8F20A7FEB1F95939B3A887B36F2363D30F20A7FEB1F95939B9A45F3DA5B58D2F3F20A7FEB1F95939B8C75B2EE7FE2FDD0F20A7FEB1F95939B93ED543DAD75E725F20A7FEB1F95939BDAA7640821BD5144F20A7FEB1F95939B77B986303E3CE2B010010000';
///
Dynamsoft.WebTwainEnv.Trial = true;
///
Dynamsoft.WebTwainEnv.ActiveXInstallWithCAB = false;
///
// Dynamsoft.WebTwainEnv.ResourcesPath = 'Resources';

/// All callbacks are defined in the dynamsoft.webtwain.install.js file, you can customize them.

// Dynamsoft.WebTwainEnv.RegisterEvent('OnWebTwainReady', function(){
// 		// webtwain has been inited
// });

