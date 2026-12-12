package view.Componentes;

import javax.swing.Icon;
import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Component;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.geom.Arc2D;
import java.awt.geom.Ellipse2D;
import java.awt.geom.Line2D;
import java.awt.geom.Path2D;
import java.awt.geom.RoundRectangle2D;

public final class Icones {
    private Icones() { }

    private abstract static class Desenho implements Icon {
        private final int tamanho;
        private final Color cor;

        Desenho(int tamanho, Color cor) {
            this.tamanho = tamanho;
            this.cor = cor;
        }

        abstract void desenhar(Graphics2D g, float t);

        @Override
        public void paintIcon(Component c, Graphics g, int x, int y) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setRenderingHint(RenderingHints.KEY_STROKE_CONTROL, RenderingHints.VALUE_STROKE_PURE);
            g2.translate(x, y);
            g2.setColor(cor);
            g2.setStroke(new BasicStroke(tamanho / 11f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
            desenhar(g2, tamanho);
            g2.dispose();
        }

        @Override
        public int getIconWidth() { return tamanho; }

        @Override
        public int getIconHeight() { return tamanho; }
    }

    public static Icon mais(int s, Color cor) {
        return new Desenho(s, cor) {
            @Override void desenhar(Graphics2D g, float t) {
                g.draw(new Line2D.Float(t * .5f, t * .2f, t * .5f, t * .8f));
                g.draw(new Line2D.Float(t * .2f, t * .5f, t * .8f, t * .5f));
            }
        };
    }

    public static Icon usuario(int s, Color cor) {
        return new Desenho(s, cor) {
            @Override void desenhar(Graphics2D g, float t) {
                g.fill(new Ellipse2D.Float(t * .32f, t * .14f, t * .36f, t * .36f));
                g.fill(new Arc2D.Float(t * .16f, t * .58f, t * .68f, t * .8f, 0, 180, Arc2D.CHORD));
            }
        };
    }

    public static Icon grupo(int s, Color cor) {
        return new Desenho(s, cor) {
            @Override void desenhar(Graphics2D g, float t) {
                g.fill(new Ellipse2D.Float(t * .12f, t * .2f, t * .28f, t * .28f));
                g.fill(new Arc2D.Float(t * .02f, t * .56f, t * .48f, t * .62f, 0, 180, Arc2D.CHORD));
                g.fill(new Ellipse2D.Float(t * .56f, t * .2f, t * .28f, t * .28f));
                g.fill(new Arc2D.Float(t * .5f, t * .56f, t * .48f, t * .62f, 0, 180, Arc2D.CHORD));
                g.fill(new Ellipse2D.Float(t * .34f, t * .08f, t * .32f, t * .32f));
                g.fill(new Arc2D.Float(t * .22f, t * .5f, t * .56f, t * .78f, 0, 180, Arc2D.CHORD));
            }
        };
    }

    public static Icon grafico(int s, Color cor) {
        return new Desenho(s, cor) {
            @Override void desenhar(Graphics2D g, float t) {
                g.fill(new RoundRectangle2D.Float(t * .16f, t * .52f, t * .18f, t * .34f, 4, 4));
                g.fill(new RoundRectangle2D.Float(t * .41f, t * .32f, t * .18f, t * .54f, 4, 4));
                g.fill(new RoundRectangle2D.Float(t * .66f, t * .16f, t * .18f, t * .70f, 4, 4));
            }
        };
    }

    public static Icon megafone(int s, Color cor) {
        return new Desenho(s, cor) {
            @Override void desenhar(Graphics2D g, float t) {
                Path2D p = new Path2D.Float();
                p.moveTo(t * .12f, t * .40f);
                p.lineTo(t * .38f, t * .40f);
                p.lineTo(t * .80f, t * .16f);
                p.lineTo(t * .80f, t * .84f);
                p.lineTo(t * .38f, t * .60f);
                p.lineTo(t * .12f, t * .60f);
                p.closePath();
                g.fill(p);
                g.fill(new RoundRectangle2D.Float(t * .24f, t * .6f, t * .14f, t * .26f, 4, 4));
            }
        };
    }

    public static Icon check(int s, Color cor) {
        return new Desenho(s, cor) {
            @Override void desenhar(Graphics2D g, float t) {
                Path2D p = new Path2D.Float();
                p.moveTo(t * .2f, t * .54f);
                p.lineTo(t * .42f, t * .74f);
                p.lineTo(t * .82f, t * .28f);
                g.draw(p);
            }
        };
    }

    public static Icon fechar(int s, Color cor) {
        return new Desenho(s, cor) {
            @Override void desenhar(Graphics2D g, float t) {
                g.draw(new Line2D.Float(t * .25f, t * .25f, t * .75f, t * .75f));
                g.draw(new Line2D.Float(t * .75f, t * .25f, t * .25f, t * .75f));
            }
        };
    }

    public static Icon seta(int s, Color cor) {
        return new Desenho(s, cor) {
            @Override void desenhar(Graphics2D g, float t) {
                g.draw(new Line2D.Float(t * .78f, t * .5f, t * .22f, t * .5f));
                Path2D p = new Path2D.Float();
                p.moveTo(t * .46f, t * .26f);
                p.lineTo(t * .22f, t * .5f);
                p.lineTo(t * .46f, t * .74f);
                g.draw(p);
            }
        };
    }

    public static Icon balao(int s, Color cor) {
        return new Desenho(s, cor) {
            @Override void desenhar(Graphics2D g, float t) {
                g.fill(new RoundRectangle2D.Float(t * .10f, t * .16f, t * .80f, t * .54f, t * .26f, t * .26f));
                Path2D p = new Path2D.Float();
                p.moveTo(t * .26f, t * .62f);
                p.lineTo(t * .26f, t * .88f);
                p.lineTo(t * .52f, t * .64f);
                p.closePath();
                g.fill(p);
            }
        };
    }

    public static Icon enviar(int s, Color cor) {
        return new Desenho(s, cor) {
            @Override void desenhar(Graphics2D g, float t) {
                Path2D p = new Path2D.Float();
                p.moveTo(t * .10f, t * .14f);
                p.lineTo(t * .92f, t * .50f);
                p.lineTo(t * .10f, t * .86f);
                p.lineTo(t * .26f, t * .50f);
                p.closePath();
                g.fill(p);
            }
        };
    }

    public static Icon imagem(int s, Color cor) {
        return new Desenho(s, cor) {
            @Override void desenhar(Graphics2D g, float t) {
                g.draw(new RoundRectangle2D.Float(t * .12f, t * .18f, t * .76f, t * .64f, t * .14f, t * .14f));
                g.fill(new Ellipse2D.Float(t * .30f, t * .31f, t * .15f, t * .15f));
                Path2D p = new Path2D.Float();
                p.moveTo(t * .14f, t * .74f);
                p.lineTo(t * .38f, t * .54f);
                p.lineTo(t * .54f, t * .67f);
                p.lineTo(t * .66f, t * .53f);
                p.lineTo(t * .86f, t * .72f);
                g.draw(p);
            }
        };
    }
}
