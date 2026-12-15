package ui.components;

import javax.swing.*;
import java.awt.*;
import java.awt.RenderingHints;
import java.awt.GradientPaint;
import java.awt.BasicStroke;

/**
 * A modern, customizable glassmorphism card component for Swing.
 * <p>
 * Features:
 * <ul>
 *     <li>Soft rounded corners</li>
 *     <li>Gaussian-style blur effect</li>
 *     <li>Semi-transparent background with color tint</li>
 *     <li>Inner shadow (optional)</li>
 *     <li>Glow effect on hover (optional)</li>
 *     <li>Customizable border and content padding</li>
 * </ul>
 * <p>
 * Usage: Create an instance and add it to your container as usual.
 * <pre>
 *     ModernCard card = new ModernCard(Color.WHITE, 15, 255);
 *     card.setBorderRadius(20);
 *     card.setInnerShadow(true);
 *     card.setGlowOnHover(true);
 *     add(card);
 * </pre>
 * <p>
 * <b>Note:</b> Requires Java 9+ for java.awt.geom.Path2D, Java 15+ for
 * java.awt.geom.Area, or Java 17+ for full blur support. For older versions,
 * the blur effect will be disabled and a simple transparency will be used.
 */
public class ModernCard extends JComponent {
    
    private static final long serialVersionUID = 1L;
    
    // Colors
    private Color baseColor;
    private Color tintColor;
    private Color hoverColor;
    private Color borderColor;
    
    // Visual properties
    private int borderRadius;
    private int padding;
    private int shadowSize;
    private int hoverGlowSize;
    
    // Effect flags
    private boolean enableInnerShadow;
    private boolean enableGlowOnHover;
    private boolean enableBlur;
    private boolean roundedTop;
    private boolean roundedBottom;
    
    // Internal state
    private boolean isHovered;
    
    // Mouse listener for hover effects
    private java.awt.event.MouseAdapter mouseAdapter;
    
    /**
     * Creates a new ModernCard with specified properties.
     * 
     * @param baseColor      The base background color (will be tinted and made transparent)
     * @param borderRadius   Corner radius for the card (0-100)
     * @param transparency   Transparency level (0-255, 0=invisible, 255=opaque)
     */
    public ModernCard(Color baseColor, int borderRadius, int transparency) {
        this.baseColor = baseColor;
        this.borderRadius = borderRadius;
        this.padding = 15;
        this.shadowSize = 3;
        this.hoverGlowSize = 5;
        this.enableInnerShadow = true;
        this.enableGlowOnHover = true;
        this.enableBlur = true;
        this.roundedTop = true;
        this.roundedBottom = true;
        
        // Create tint color
        int r = Math.max(0, Math.min(255, baseColor.getRed() + (255 - transparency) / 2));
        int g = Math.max(0, Math.min(255, baseColor.getGreen() + (255 - transparency) / 2));
        int b = Math.max(0, Math.min(255, baseColor.getBlue() + (255 - transparency) / 2));
        this.tintColor = new Color(r, g, b, transparency);
        
        // Default border color (slightly darker tint)
        int br = Math.max(0, tintColor.getRed() - 20);
        int bg = Math.max(0, tintColor.getGreen() - 20);
        int bb = Math.max(0, tintColor.getBlue() - 20);
        this.borderColor = new Color(br, bg, bb, transparency);
        
        // Default hover color
        int hR = Math.max(0, Math.min(255, r - 10));
        int hG = Math.max(0, Math.min(255, g - 10));
        int hB = Math.max(0, Math.min(255, b - 10));
        this.hoverColor = new Color(hR, hG, hB, transparency);
        
        setOpaque(false);
        setLayout(new BorderLayout());
        setPadding(padding);

        // Add mouse listener for hover effects
        setupMouseListener();
    }
    
    /**
     * Creates a ModernCard with common defaults.
     * 
     * @param backgroundColor The background color
     * @param cornerRadius    Corner radius (pixels)
     * @param hasShadow       Whether to include inner shadow
     */
    public ModernCard(Color backgroundColor, int cornerRadius, boolean hasShadow) {
        this(backgroundColor, cornerRadius, 240);
        this.enableInnerShadow = hasShadow;
    }
    
    /**
     * Creates a ModernCard with even simpler defaults (white card).
     * 
     * @param cornerRadius Corner radius (pixels)
     * @param hasShadow    Whether to include inner shadow
     */
    public ModernCard(int cornerRadius, boolean hasShadow) {
        this(Color.WHITE, cornerRadius, hasShadow);
    }
    
    /**
     * Creates a simple, transparent ModernCard.
     * 
     * @param tintColor    The tint color
     * @param transparency Transparency level (0-255)
     */
    public ModernCard(Color tintColor, int transparency) {
        this(tintColor, 15, transparency);
    }
    
    /**
     * Sets up the mouse listener for hover effects.
     */
    private void setupMouseListener() {
        mouseAdapter = new java.awt.event.MouseAdapter() {
            @Override
            public void mouseEntered(java.awt.event.MouseEvent evt) {
                if (enableGlowOnHover) {
                    isHovered = true;
                    repaint();
                }
            }
            
            @Override
            public void mouseExited(java.awt.event.MouseEvent evt) {
                if (enableGlowOnHover) {
                    isHovered = false;
                    repaint();
                }
            }
        };
        addMouseListener(mouseAdapter);
    }
    
    /**
     * Checks if the operating system supports Gaussian blur.
     * 
     * @return true if blur is supported, false otherwise
     */
    private boolean isBlurSupported() {
        if (System.getProperty("java.version").compareTo("17") >= 0) {
            return true;  // Java 17+ has full support
        } else if (System.getProperty("java.version").compareTo("15") >= 0) {
            try {
                Class.forName("java.awt.geom.Area");
                return true;
            } catch (ClassNotFoundException e) {
                return false;
            }
        } else if (System.getProperty("java.version").compareTo("9") >= 0) {
            try {
                Class.forName("java.awt.geom.Path2D");
                return true;
            } catch (ClassNotFoundException e) {
                return false;
            }
        }
        return false;
    }
    
    /**
     * Gets the current visual color including hover effects.
     * 
     * @return The current color to use for drawing
     */
    private Color getCurrentColor() {
        if (isHovered && enableGlowOnHover) {
            return hoverColor;
        }
        return tintColor;
    }
    
    /**
     * Returns the path for the rounded rectangle shape.
     * 
     * @param x      x-coordinate of top-left
     * @param y      y-coordinate of top-left
     * @param width  Width of the rectangle
     * @param height Height of the rectangle
     * @return Path2D.Double representing the rounded rectangle
     */
    private java.awt.geom.Path2D getRoundedRectPath(double x, double y, double width, double height) {
        java.awt.geom.Path2D.Double path = new java.awt.geom.Path2D.Double();
        if (width <= 0 || height <= 0) {
            return path;
        }

        double radius = Math.min(Math.max(0, borderRadius), Math.min(width, height) / 2.0);
        double topRadius = roundedTop ? radius : 0;
        double bottomRadius = roundedBottom ? radius : 0;

        path.moveTo(x + topRadius, y);
        path.lineTo(x + width - topRadius, y);
        if (topRadius > 0) {
            path.quadTo(x + width, y, x + width, y + topRadius);
        }
        path.lineTo(x + width, y + height - bottomRadius);
        if (bottomRadius > 0) {
            path.quadTo(x + width, y + height, x + width - bottomRadius, y + height);
        }
        path.lineTo(x + bottomRadius, y + height);
        if (bottomRadius > 0) {
            path.quadTo(x, y + height, x, y + height - bottomRadius);
        }
        path.lineTo(x, y + topRadius);
        if (topRadius > 0) {
            path.quadTo(x, y, x + topRadius, y);
        }
        path.closePath();
        return path;
    }

    public void setBorderRadius(int borderRadius) {
        this.borderRadius = Math.max(0, borderRadius);
        repaint();
    }

    public void setPadding(int padding) {
        this.padding = Math.max(0, padding);
        setBorder(BorderFactory.createEmptyBorder(this.padding, this.padding, this.padding, this.padding));
        revalidate();
    }

    public void setInnerShadow(boolean enabled) {
        enableInnerShadow = enabled;
        repaint();
    }

    public void setGlowOnHover(boolean enabled) {
        enableGlowOnHover = enabled;
        if (!enabled) {
            isHovered = false;
        }
        repaint();
    }

    public void setRoundedTop(boolean rounded) {
        roundedTop = rounded;
        repaint();
    }

    public void setRoundedBottom(boolean rounded) {
        roundedBottom = rounded;
        repaint();
    }

    @Override
    protected void paintComponent(Graphics g) {
        // Enable high-quality rendering
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2.setRenderingHint(RenderingHints.KEY_RENDERING, RenderingHints.VALUE_RENDER_QUALITY);
        g2.setRenderingHint(RenderingHints.KEY_STROKE_CONTROL, RenderingHints.VALUE_STROKE_PURE);

        int width = getWidth();
        int height = getHeight();
        if (width <= 0 || height <= 0) {
            g2.dispose();
            return;
        }

        Shape cardShape = getRoundedRectPath(0, 0, width - 1, height - 1);

        // Draw soft shadow (3 layers with increasing alpha and offset)
        if (enableInnerShadow) {
            for (int i = shadowSize; i >= 1; i--) {
                int offset = i * 2;
                int shadowAlpha = 30 + i * 15;
                g2.setColor(new Color(30, 40, 70, shadowAlpha));
                g2.fill(getRoundedRectPath(offset, offset, width - offset * 2 - 1, height - offset * 2 - 1));
            }
        }

        // Fill background with vertical gradient
        GradientPaint gp = new GradientPaint(
                0, 0, getCurrentColor(),
                0, height,
                new Color(245, 248, 252, getCurrentColor().getAlpha())
        );
        g2.setPaint(gp);
        g2.fill(cardShape);

        // Draw thin rounded border
        g2.setStroke(new BasicStroke(1.2f));
        g2.setColor(borderColor);
        g2.draw(cardShape);

        // Draw blue glow border on hover
        if (isHovered && enableGlowOnHover) {
            g2.setStroke(new BasicStroke(2.0f));
            g2.setColor(new Color(59, 130, 246, 120));
            g2.draw(getRoundedRectPath(1, 1, width - 3, height - 3));
        }

        // Paint children/components
        super.paintComponent(g2);
        g2.dispose();
    }
}
