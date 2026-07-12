/**
 * I am sorry for this hack. We couldn't find another way to it for rtl fix for color picker
 * 
 * (one of the ways we thought of was to change the librairy itself but we didn't do it because
 * anyone could change its version and the changes will go)
 * 
 * @param {JQuery} caller 
 *      The jquery object of the element that opens the colorpicker
 * @param {Number} colorPickerPosition
 *      The position of the colorpicker in the page
 * @param {JQuery} select
 *      The select element containing the options of the colorpicker
 */
function colorPickerRtlFix(caller, colorPickerPosition, select) {
    // open the color picker to initialize the left attribute
    caller.click(function () {
        // take the left position of the picker (it is the first color picker in the page)
        var left = caller.position().left;
        // take the top position of the corresponding span
        var top = caller.position().top;
        // set the right position attribute of the picker and remove the left attribute 
        // and set the height attribute of the picker to keep the picker inside the div
        $(".simplecolorpicker.picker").eq(colorPickerPosition).css({
            left: "auto",
            right: "calc(100% - " + left + "px - 14px)",
            "max-height": "calc(100% - " + top + "px - 15px)"
        });
    });
}