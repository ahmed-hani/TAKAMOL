/**
 * Pages.js — adapted from the old viewer's Pages.js
 *
 * Provides page manipulation for the enterprise PDF viewer:
 *   InsertPageAtIndex, AddPageAbove, AddPageUnder, AddNewPageThumbnail,
 *   RemoveAddedPage, Replace, CancelReplace, Delete, CancelDelete,
 *   RotatePage, Rotate, Flip, getRotationDegrees,
 *   jQuery.fn.rotate / .flip
 *
 * Globals expected from enterprise-viewer.js:
 *   window.AddedPagesDictionary, window.PageContentDictionary,
 *   window.AnnotationsArray, window.DrawAnnotationObject
 */

/* ── Track how many blank pages were inserted after each real page ── */
window.NumberOfPagesAfterRealPage = {};

/* ═══════════════════════════════════════════════════════════════════
   Page insertion
═══════════════════════════════════════════════════════════════════ */

function InsertPageAtIndex(index, imageName, newPageIndex) {

    if (!newPageIndex) {
        if (NumberOfPagesAfterRealPage[index]) {
            NumberOfPagesAfterRealPage[index] = parseInt(NumberOfPagesAfterRealPage[index]) + 1;
        } else {
            NumberOfPagesAfterRealPage[index] = 1;
        }
        newPageIndex = index + '.' + NumberOfPagesAfterRealPage[index];
    }

    /* Reference page for dimensions */
    var refPage = index === 0
        ? document.getElementById('pageContainer1')
        : document.getElementById('pageContainer' + index);

    var refWidth  = refPage ? refPage.style.width  : '600px';
    var refHeight = refPage ? refPage.style.height : '800px';

    /* Anchor element */
    var a = document.createElement('a');
    a.name = String(newPageIndex);

    /* Page container */
    var div = document.createElement('div');
    div.id        = 'pageContainer' + newPageIndex;
    div.className = 'page';
    div.style.width  = refWidth;
    div.style.height = refHeight;

    /* textLayer (annotation target) */
    var replacementDiv = document.createElement('div');
    replacementDiv.className   = 'textLayer';
    replacementDiv.style.cssText = 'position:absolute; top:0; left:0; width:100%; height:100%;';

    /* image */
    var img = document.createElement('img');
    img.src = imageName;
    img.style.cssText = 'width:100%; height:100%; display:block;';

    img.addEventListener('click', function (e) {
        if (document.getElementById('hd_AnnotationIndex') &&
            parseInt(document.getElementById('hd_AnnotationIndex').value) > -1) {
            var newAnnotation = AddAnnotationObject(e, newPageIndex, replacementDiv, AnnotationsArray);
            DrawAnnotationObject(newAnnotation, $(replacementDiv));
        }
    }, true);

    replacementDiv.appendChild(img);
    div.appendChild(replacementDiv);

    window.AddedPagesDictionary.pagesById[newPageIndex] = replacementDiv;
    if (!window.AddedPagesDictionary.pagesIndexes) {
        window.AddedPagesDictionary.pagesIndexes = [];
    }
    window.AddedPagesDictionary.pagesIndexes.push(newPageIndex);

    /* Insert into DOM after the reference page */
    var realPageAbove = index === 0
        ? document.getElementById('pageContainer1')
        : document.getElementById('pageContainer' + index);

    if (index === 0) {
        $(a).insertBefore($(realPageAbove));
    } else {
        $(a).insertAfter($(realPageAbove));
    }
    $(div).insertAfter($(a));

    window.AddedPagesDictionary.pages.push({
        pageViewDiv    : div,
        divInnerHtml   : div.innerHTML,
        realBeforeIndex: index - 1,
        newPageIndex   : newPageIndex,
        pageViewImage  : imageName
    });

    /* Draw any existing annotations for this page index */
    var pageAnnotations = window.AnnotationsArray["'" + newPageIndex + "'"];
    if (pageAnnotations) {
        for (var i = pageAnnotations.length - 1; i >= 0; i--) {
            DrawAnnotationObject(pageAnnotations[i], $(replacementDiv));
        }
    }

    return newPageIndex;
}

function AddPageAbove(pageNumber, imageName) {
    if (!pageNumber) pageNumber = _getActionBarPage() - 1;
    if (!imageName)  imageName  = _getUploadedImage();
    _hideActionBar();
    var newPageNumber = InsertPageAtIndex(pageNumber, imageName);
    AddNewPageThumbnail(pageNumber, newPageNumber, imageName);
}

function AddPageUnder(pageNumber, imageName) {
    if (!pageNumber) pageNumber = _getActionBarPage();
    if (!imageName)  imageName  = _getUploadedImage();
    _hideActionBar();
    var newPageNumber = InsertPageAtIndex(pageNumber, imageName);
    AddNewPageThumbnail(pageNumber, newPageNumber, imageName);
}

/* ═══════════════════════════════════════════════════════════════════
   Thumbnail for added pages
═══════════════════════════════════════════════════════════════════ */

function AddNewPageThumbnail(pageNumber, newPageNumber, imageName) {
    var refThumb = document.getElementById('thumbnailContainer' + (pageNumber === 0 ? 1 : pageNumber));
    if (!refThumb) return;

    var w = refThumb.offsetWidth  || 100;
    var h = refThumb.offsetHeight || 130;

    /* Wrapper */
    var wrap = document.createElement('div');
    wrap.id        = 'newThumbnailContainer' + newPageNumber;
    wrap.className = 'thumbnail-wrap';
    wrap.style.cssText = 'position:relative; width:' + w + 'px; height:' + h + 'px; margin:4px;';

    /* Thumbnail image */
    var img = document.createElement('img');
    img.src = imageName;
    img.style.cssText = 'width:100%; height:100%; display:block; border:2px solid transparent; box-sizing:border-box;';

    /* Overlay tint */
    var overlay = document.createElement('div');
    overlay.id = 'newThumbnailOverlay' + newPageNumber;
    overlay.style.cssText = 'position:absolute; top:0; left:0; width:100%; height:100%; background:#eee; opacity:0.3; pointer-events:none;';

    /* Remove button */
    var removeBtn = document.createElement('button');
    removeBtn.title = 'Remove page';
    removeBtn.style.cssText = 'position:absolute; top:50%; left:50%; transform:translate(-50%,-50%); background:#c00; color:#fff; border:none; border-radius:50%; width:28px; height:28px; cursor:pointer; font-size:16px; line-height:1;';
    removeBtn.textContent = '✕';
    removeBtn.addEventListener('click', function () { RemoveAddedPage(newPageNumber); });

    wrap.appendChild(img);
    wrap.appendChild(overlay);
    wrap.appendChild(removeBtn);

    /* Click to navigate */
    wrap.addEventListener('click', function (e) {
        if (e.target === removeBtn) return;
        var target = document.getElementById('pageContainer' + newPageNumber);
        if (target) target.scrollIntoView({ behavior: 'smooth', block: 'start' });
    });

    /* Insert after the reference thumbnail */
    if (pageNumber === 0) {
        $(wrap).insertBefore($(refThumb));
    } else {
        $(wrap).insertAfter($(refThumb));
    }
}

/* ═══════════════════════════════════════════════════════════════════
   Remove added page
═══════════════════════════════════════════════════════════════════ */

function RemoveAddedPage(newPageNumber) {
    $('#pageContainer' + newPageNumber).hide();
    $('#newThumbnailContainer' + newPageNumber).hide();

    window.AddedPagesDictionary.pagesById[newPageNumber] = null;
    var idx = window.AddedPagesDictionary.pagesIndexes.indexOf(newPageNumber);
    if (idx > -1) window.AddedPagesDictionary.pagesIndexes.splice(idx, 1);
}

/* ═══════════════════════════════════════════════════════════════════
   Replace page with image
═══════════════════════════════════════════════════════════════════ */

function Replace(pageNumber, replacementImageName) {
    if (!pageNumber)           pageNumber           = _getActionBarPage();
    if (!replacementImageName) replacementImageName = _getUploadedImage();
    _hideActionBar();

    /* Hide original annotations */
    var annots = window.AnnotationsArray["'" + pageNumber + "'"];
    if (annots) {
        $(annots).each(function () {
            this.Hidden = true;
            if (this.DIV) this.DIV.remove();
        });
    }

    CancelReplace(pageNumber);
    CancelDelete(pageNumber);

    var div    = document.getElementById('pageContainer' + pageNumber);
    var canvas = div.querySelector('canvas');
    if (canvas) canvas.style.display = 'none';

    var img = document.createElement('img');
    img.src = replacementImageName;
    img.id  = 'replacementImage' + pageNumber;
    img.style.cssText = 'width:' + div.style.width + '; height:' + div.style.height + '; display:block;';
    div.appendChild(img);

    if (window.PageContentDictionary[pageNumber]) {
        window.PageContentDictionary[pageNumber].IsReplaced           = true;
        window.PageContentDictionary[pageNumber].IsOriginal           = false;
        window.PageContentDictionary[pageNumber].ReplacementImageName = replacementImageName;
    } else {
        window.PageContentDictionary[pageNumber] = { IsOriginal: false, IsReplaced: true, IsDeleted: false, ReplacementImageName: replacementImageName };
    }

    /* Thumbnail */
    var thumbCanvas = document.getElementById('thumbnail' + pageNumber);
    if (thumbCanvas) {
        $(thumbCanvas).hide();
        var thumbWrap = thumbCanvas.closest('.thumbnail-wrap') || document.getElementById('thumbnailContainer' + pageNumber);
        if (thumbWrap) {
            var ti = document.createElement('img');
            ti.id  = 'newThumbnailImage' + pageNumber;
            ti.src = replacementImageName;
            ti.style.cssText = 'width:' + (thumbWrap.offsetWidth - 4) + 'px; height:' + (thumbWrap.offsetHeight - 4) + 'px; display:block;';
            thumbWrap.appendChild(ti);

            var resetBtn = document.createElement('button');
            resetBtn.id    = 'thumbnailResetButton' + pageNumber;
            resetBtn.title = 'Restore original';
            resetBtn.style.cssText = 'position:absolute; top:50%; left:50%; transform:translate(-50%,-50%); background:#1ab394; color:#fff; border:none; border-radius:50%; width:28px; height:28px; cursor:pointer; font-size:16px;';
            resetBtn.textContent = '↺';
            resetBtn.addEventListener('click', function () { CancelReplace(pageNumber); });
            if (thumbWrap.style.position !== 'absolute') thumbWrap.style.position = 'relative';
            thumbWrap.appendChild(resetBtn);
        }
    }
}

function CancelReplace(pageNumber) {
    try {
        if (window.PageContentDictionary[pageNumber] && window.PageContentDictionary[pageNumber].IsReplaced) {
            var div    = document.getElementById('pageContainer' + pageNumber);
            var canvas = div.querySelector('canvas');
            if (canvas) canvas.style.display = '';

            $('#replacementImage'   + pageNumber).remove();
            $('#newThumbnailImage'  + pageNumber).remove();
            $('#thumbnailResetButton' + pageNumber).remove();

            var thumbCanvas = document.getElementById('thumbnail' + pageNumber);
            if (thumbCanvas) $(thumbCanvas).show();

            /* Restore hidden annotations, remove ones added after replace */
            var annots = window.AnnotationsArray["'" + pageNumber + "'"];
            if (annots) {
                var tl = div.querySelector('.textLayer');
                for (var i = annots.length - 1; i >= 0; i--) {
                    if (!annots[i].Hidden) {
                        if (annots[i].DIV) annots[i].DIV.remove();
                        annots.splice(i, 1);
                    } else {
                        annots[i].Hidden = false;
                        DrawAnnotationObject(annots[i], $(tl));
                    }
                }
            }
            window.PageContentDictionary[pageNumber].IsReplaced = false;
            window.PageContentDictionary[pageNumber].IsOriginal  = true;
        }
    } catch (e) { console.warn('CancelReplace:', e); }
}

/* ═══════════════════════════════════════════════════════════════════
   Delete / restore page
═══════════════════════════════════════════════════════════════════ */

function Delete(pageNumber) {
    if (!pageNumber) {
        pageNumber = _getActionBarPage();
        var annots = window.AnnotationsArray["'" + pageNumber + "'"];
        if (annots) {
            $(annots).each(function () {
                this.Hidden = true;
                if (this.DIV) this.DIV.remove();
            });
        }
    }
    _hideActionBar();

    CancelReplace(pageNumber);
    CancelDelete(pageNumber);

    var div    = document.getElementById('pageContainer' + pageNumber);
    var canvas = div.querySelector('canvas');
    if (canvas) canvas.style.display = 'none';

    var msg = document.createElement('div');
    msg.id  = 'messageDiv' + pageNumber;
    msg.style.cssText = 'text-align:center; font-size:20px; padding-top:' + (div.offsetHeight / 3) + 'px; color:#999;';
    msg.textContent = 'Page ' + pageNumber + ' Deleted';
    div.appendChild(msg);

    if (window.PageContentDictionary[pageNumber]) {
        window.PageContentDictionary[pageNumber].IsDeleted  = true;
        window.PageContentDictionary[pageNumber].IsOriginal = false;
        window.PageContentDictionary[pageNumber].IsReplaced = false;
    } else {
        window.PageContentDictionary[pageNumber] = { IsOriginal: false, IsReplaced: false, IsDeleted: true };
    }

    /* Thumbnail overlay */
    var thumbWrap = document.getElementById('thumbnailContainer' + pageNumber);
    if (thumbWrap && !document.getElementById('thumbnailOverlay' + pageNumber)) {
        if (thumbWrap.style.position !== 'absolute') thumbWrap.style.position = 'relative';

        var ov = document.createElement('div');
        ov.id  = 'thumbnailOverlay' + pageNumber;
        ov.style.cssText = 'position:absolute; top:0; left:0; width:100%; height:100%; background:#000; opacity:0.6; pointer-events:none;';

        var restoreBtn = document.createElement('button');
        restoreBtn.id    = 'thumbnailResetButton' + pageNumber;
        restoreBtn.title = 'Restore page';
        restoreBtn.style.cssText = 'position:absolute; top:50%; left:50%; transform:translate(-50%,-50%); background:#1ab394; color:#fff; border:none; border-radius:50%; width:28px; height:28px; cursor:pointer; font-size:16px;';
        restoreBtn.textContent = '↺';
        restoreBtn.addEventListener('click', function () { CancelDelete(pageNumber); });

        thumbWrap.appendChild(ov);
        thumbWrap.appendChild(restoreBtn);
    }
}

function CancelDelete(pageNumber) {
    try {
        if (window.PageContentDictionary[pageNumber] && window.PageContentDictionary[pageNumber].IsDeleted) {
            var div    = document.getElementById('pageContainer' + pageNumber);
            var canvas = div.querySelector('canvas');
            if (canvas) canvas.style.display = '';

            $('#messageDiv' + pageNumber).remove();
            $('#thumbnailOverlay' + pageNumber).remove();
            $('#thumbnailResetButton' + pageNumber).remove();

            /* Restore hidden annotations */
            var annots = window.AnnotationsArray["'" + pageNumber + "'"];
            if (annots) {
                var tl = div.querySelector('.textLayer');
                for (var i = annots.length - 1; i >= 0; i--) {
                    if (annots[i].Hidden) {
                        annots[i].Hidden = false;
                        DrawAnnotationObject(annots[i], $(tl));
                    }
                }
            }
            window.PageContentDictionary[pageNumber].IsDeleted  = false;
            window.PageContentDictionary[pageNumber].IsOriginal = true;
        }
    } catch (e) { console.warn('CancelDelete:', e); }
}

/* ═══════════════════════════════════════════════════════════════════
   Rotate / Flip
═══════════════════════════════════════════════════════════════════ */

function Rotate(clockwise) {
    _hideActionBar();
    var pageNumber = _getActionBarPage();
    RotatePage(pageNumber, clockwise);
}

function RotatePage(pageNumber, clockwise) {
    var div       = document.getElementById('pageContainer' + pageNumber);
    var current   = getRotationDegrees($(div));
    var degree    = current + (clockwise === false ? -90 : 90);

    $(div).rotate(degree);

    var thumbId   = (String(pageNumber).indexOf('.') > -1)
                  ? 'newThumbnailContainer' + pageNumber
                  : 'thumbnailContainer'    + pageNumber;
    var thumb     = document.getElementById(thumbId);
    if (thumb) $(thumb).rotate(degree);

    var pageData = window.PageContentDictionary[pageNumber] || window.AddedPagesDictionary.pagesById[pageNumber];
    if (pageData) pageData.IsRotated = !pageData.IsRotated;
}

function Flip(type) {
    var pageNumber = _getActionBarPage();
    var div        = document.getElementById('pageContainer' + pageNumber);
    $(div).flip(type);

    var thumbId = (String(pageNumber).indexOf('.') > -1)
                ? 'newThumbnailContainer' + pageNumber
                : 'thumbnailContainer'    + pageNumber;
    var thumb   = document.getElementById(thumbId);
    if (thumb) $(thumb).flip(type);
}

/* Right-click context menu on sidebar thumbnails is provided by
   makecontextMenuonPages() in Annotations.js (jquery.contextMenu plugin).
   It is invoked from enterprise-viewer.js after buildThumbnails() finishes. */

/* ═══════════════════════════════════════════════════════════════════
   jQuery plugins (matching old viewer)
═══════════════════════════════════════════════════════════════════ */

jQuery.fn.rotate = function (degrees) {
    return this.css({
        '-webkit-transform': 'rotate(' + degrees + 'deg)',
        '-moz-transform'   : 'rotate(' + degrees + 'deg)',
        '-ms-transform'    : 'rotate(' + degrees + 'deg)',
        'transform'        : 'rotate(' + degrees + 'deg)'
    });
};

jQuery.fn.flip = function (type) {
    return this.each(function () {
        var el  = $(this);
        var cls = el.attr('class') || '';
        if (type === 'Horizontal') {
            var flipped = cls.indexOf('flippedH') > -1;
            el.toggleClass('flippedH');
            el.css({ transform: flipped ? 'scale(1,1)' : 'scale(-1,1)',
                     '-webkit-transform': flipped ? 'scale(1,1)' : 'scale(-1,1)' });
        } else if (type === 'Vertical') {
            var flippedV = cls.indexOf('flippedV') > -1;
            el.toggleClass('flippedV');
            el.css({ transform: flippedV ? 'scale(1,1)' : 'scale(1,-1)',
                     '-webkit-transform': flippedV ? 'scale(1,1)' : 'scale(1,-1)' });
        }
    });
};

/* ═══════════════════════════════════════════════════════════════════
   Helpers
═══════════════════════════════════════════════════════════════════ */

function getRotationDegrees(obj) {
    var matrix = obj.css('transform') || obj.css('-webkit-transform') || 'none';
    if (matrix === 'none') return 0;
    var vals  = matrix.split('(')[1].split(')')[0].split(',');
    var angle = Math.round(Math.atan2(parseFloat(vals[1]), parseFloat(vals[0])) * (180 / Math.PI));
    return angle < 0 ? angle + 360 : angle;
}

function _getActionBarPage() {
    var bar = document.getElementById('pageactionbar');
    return bar ? bar.pageNumber : 0;
}

function _getUploadedImage() {
    var el = document.getElementById('hd_UploadedImageName');
    return el ? el.value : '';
}

function _hideActionBar() {
    var bar = document.getElementById('pageactionbar');
    if (bar) bar.style.display = 'none';
}
