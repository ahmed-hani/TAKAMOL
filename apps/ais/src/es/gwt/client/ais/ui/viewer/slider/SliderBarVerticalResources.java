package es.gwt.client.ais.ui.viewer.slider;

import com.google.gwt.core.client.GWT;
import com.google.gwt.resources.client.ClientBundle;
import com.google.gwt.resources.client.CssResource;

/**
 * A {@link ClientBundle} that provides resources for {@link SliderBarVertical}.
 */
public interface SliderBarVerticalResources extends ClientBundle {
  public interface SliderBarVerticalResourcesCss extends CssResource {

    String sliderBarVerticalKnob();

    String sliderBarVerticalShell();

    String sliderBarVerticalShellFocused();
  }

  /**
   * The image bundle.
   */
  SliderBarVerticalResources INSTANCE = GWT
      .create(SliderBarVerticalResources.class);

  /**
   * An image used for the sliding knob.
   * @return a prototype of this image
   */
 
  /**
   * The Css.
   * @return the resource
   */
  @Source("SliderBarVertical.css")
  SliderBarVerticalResourcesCss sliderBarCss();

  
}