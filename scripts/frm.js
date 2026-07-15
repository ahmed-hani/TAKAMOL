function findFrameRec(parentFrame, frameName) {
   if ( parentFrame ) {
      if ( parentFrame.frames ) {
         if ( parentFrame.frames[frameName] ) {
            return parentFrame.frames[frameName];
         } else {
            for (var i=0; i<parentFrame.frames.length; i++) {
               var frame = findFrameRec(parentFrame.frames[i], frameName);
               if ( frame ) { return frame; }
            }
         }
      }
   }
   return null;
}

function findFrame(fn) {
   // cherche d'abord dans tous les enfants du parent
   var ret = findFrameRec(parent, fn);

   // si ne trouve pas, recherche a partir de top
   if ( ! ret ) {
      ret = findFrameRec(top, fn);
   }
   return ret;
}