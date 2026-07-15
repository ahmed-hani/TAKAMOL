package es.gwt.client.ais.mvp;

import com.google.gwt.place.shared.WithTokenizers;

import es.gwt.client.ais.place.MyPlace;
import es.gwt.client.ais.place.viewer.ViewerPlace;
import es.gwt.client.ihm.ui.mvp.ESPlaceHistoryMapper;

/**
 * PlaceHistoryMapper interface is used to attach all places which the
 * PlaceHistoryHandler should be aware of. This is done via the @WithTokenizers
 * annotation or by extending PlaceHistoryMapperWithFactory and creating a
 * separate TokenizerFactory.
 */
@WithTokenizers({ MyPlace.Tokenizer.class, ViewerPlace.Tokenizer.class })
public interface AisPlaceHistoryMapper extends ESPlaceHistoryMapper {
}
