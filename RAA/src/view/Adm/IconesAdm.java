package view.Adm;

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

/** Ícones vetoriais do painel administrativo (mesmo traço dos Icones do grupo). */
final class IconesAdm {

    private IconesAdm() { }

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
            g2.setStroke(new BasicStroke(Math.max(1.4f, tamanho / 11f), BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
            desenhar(g2, tamanho);
            g2.dispose();
        }

        @Override public int getIconWidth() { return tamanho; }
        @Override public int getIconHeight() { return tamanho; }
    }

    static Icon painel(int s, Color cor) {
        return new Desenho(s, cor) {
            @Override void desenhar(Graphics2D g, float t) {
                g.draw(new RoundRectangle2D.Float(t * .12f, t * .12f, t * .32f, t * .40f, t * .1f, t * .1f));
                g.draw(new RoundRectangle2D.Float(t * .56f, t * .12f, t * .32f, t * .24f, t * .1f, t * .1f));
                g.draw(new RoundRectangle2D.Float(t * .12f, t * .64f, t * .32f, t * .24f, t * .1f, t * .1f));
                g.draw(new RoundRectangle2D.Float(t * .56f, t * .48f, t * .32f, t * .40f, t * .1f, t * .1f));
            }
        };
    }

    static Icon escudo(int s, Color cor) {
        return new Desenho(s, cor) {
            @Override void desenhar(Graphics2D g, float t) {
                Path2D p = new Path2D.Float();
                p.moveTo(t * .5f, t * .08f);
                p.lineTo(t * .84f, t * .22f);
                p.curveTo(t * .84f, t * .58f, t * .70f, t * .80f, t * .5f, t * .92f);
                p.curveTo(t * .30f, t * .80f, t * .16f, t * .58f, t * .16f, t * .22f);
                p.closePath();
                g.draw(p);
                Path2D v = new Path2D.Float();
                v.moveTo(t * .34f, t * .50f);
                v.lineTo(t * .46f, t * .62f);
                v.lineTo(t * .68f, t * .38f);
                g.draw(v);
            }
        };
    }

    static Icon pessoas(int s, Color cor) {
        return new Desenho(s, cor) {
            @Override void desenhar(Graphics2D g, float t) {
                g.draw(new Ellipse2D.Float(t * .20f, t * .14f, t * .30f, t * .30f));
                g.draw(new Arc2D.Float(t * .06f, t * .54f, t * .58f, t * .64f, 0, 180, Arc2D.OPEN));
                g.draw(new Arc2D.Float(t * .56f, t * .18f, t * .26f, t * .26f, -60, 240, Arc2D.OPEN));
                g.draw(new Line2D.Float(t * .76f, t * .58f, t * .92f, t * .80f));
            }
        };
    }

    static Icon feed(int s, Color cor) {
        return new Desenho(s, cor) {
            @Override void desenhar(Graphics2D g, float t) {
                g.draw(new RoundRectangle2D.Float(t * .14f, t * .12f, t * .72f, t * .76f, t * .14f, t * .14f));
                g.draw(new Line2D.Float(t * .30f, t * .34f, t * .70f, t * .34f));
                g.draw(new Line2D.Float(t * .30f, t * .50f, t * .70f, t * .50f));
                g.draw(new Line2D.Float(t * .30f, t * .66f, t * .54f, t * .66f));
            }
        };
    }

    static Icon sair(int s, Color cor) {
        return new Desenho(s, cor) {
            @Override void desenhar(Graphics2D g, float t) {
                Path2D p = new Path2D.Float();
                p.moveTo(t * .48f, t * .16f);
                p.lineTo(t * .18f, t * .16f);
                p.lineTo(t * .18f, t * .84f);
                p.lineTo(t * .48f, t * .84f);
                g.draw(p);
                g.draw(new Line2D.Float(t * .40f, t * .5f, t * .86f, t * .5f));
                Path2D s2 = new Path2D.Float();
                s2.moveTo(t * .70f, t * .34f);
                s2.lineTo(t * .86f, t * .5f);
                s2.lineTo(t * .70f, t * .66f);
                g.draw(s2);
            }
        };
    }

    static Icon busca(int s, Color cor) {
        return new Desenho(s, cor) {
            @Override void desenhar(Graphics2D g, float t) {
                g.draw(new Ellipse2D.Float(t * .14f, t * .14f, t * .50f, t * .50f));
                g.draw(new Line2D.Float(t * .56f, t * .56f, t * .86f, t * .86f));
            }
        };
    }

    static Icon atualizar(int s, Color cor) {
        return new Desenho(s, cor) {
            @Override void desenhar(Graphics2D g, float t) {
                g.draw(new Arc2D.Float(t * .16f, t * .16f, t * .68f, t * .68f, 60, 290, Arc2D.OPEN));
                Path2D p = new Path2D.Float();
                p.moveTo(t * .60f, t * .10f);
                p.lineTo(t * .70f, t * .22f);
                p.lineTo(t * .56f, t * .30f);
                g.draw(p);
            }
        };
    }

    static Icon lixeira(int s, Color cor) {
        return new Desenho(s, cor) {
            @Override void desenhar(Graphics2D g, float t) {
                g.draw(new Line2D.Float(t * .16f, t * .26f, t * .84f, t * .26f));
                g.draw(new Line2D.Float(t * .40f, t * .14f, t * .60f, t * .14f));
                Path2D p = new Path2D.Float();
                p.moveTo(t * .24f, t * .26f);
                p.lineTo(t * .30f, t * .88f);
                p.lineTo(t * .70f, t * .88f);
                p.lineTo(t * .76f, t * .26f);
                g.draw(p);
                g.draw(new Line2D.Float(t * .44f, t * .42f, t * .44f, t * .72f));
                g.draw(new Line2D.Float(t * .56f, t * .42f, t * .56f, t * .72f));
            }
        };
    }

    static Icon check(int s, Color cor) {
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

    static Icon fechar(int s, Color cor) {
        return new Desenho(s, cor) {
            @Override void desenhar(Graphics2D g, float t) {
                g.draw(new Line2D.Float(t * .26f, t * .26f, t * .74f, t * .74f));
                g.draw(new Line2D.Float(t * .74f, t * .26f, t * .26f, t * .74f));
            }
        };
    }

    static Icon relogio(int s, Color cor) {
        return new Desenho(s, cor) {
            @Override void desenhar(Graphics2D g, float t) {
                g.draw(new Ellipse2D.Float(t * .12f, t * .12f, t * .76f, t * .76f));
                g.draw(new Line2D.Float(t * .5f, t * .28f, t * .5f, t * .52f));
                g.draw(new Line2D.Float(t * .5f, t * .52f, t * .66f, t * .62f));
            }
        };
    }

    static Icon documento(int s, Color cor) {
        return new Desenho(s, cor) {
            @Override void desenhar(Graphics2D g, float t) {
                Path2D p = new Path2D.Float();
                p.moveTo(t * .22f, t * .10f);
                p.lineTo(t * .60f, t * .10f);
                p.lineTo(t * .80f, t * .30f);
                p.lineTo(t * .80f, t * .90f);
                p.lineTo(t * .22f, t * .90f);
                p.closePath();
                g.draw(p);
                g.draw(new Line2D.Float(t * .36f, t * .50f, t * .66f, t * .50f));
                g.draw(new Line2D.Float(t * .36f, t * .68f, t * .66f, t * .68f));
            }
        };
    }
}
