"""KURIR TENGAH MALAM - game horor 2D. Butuh: pip install pygame
PC: WASD/panah, atau tahan klik. HP (Pydroid 3): tahan layar ke arah tujuan."""
import json, math, os, random, time, array
import pygame

W, H, T = 960, 540, 80
SAVE = os.path.join(os.path.dirname(os.path.abspath(__file__)), "save_kurir.json")
COLS, ROWS = 33, 25          # peta: jalan tiap 4 petak
MW, MH = COLS * T, ROWS * T

# (judul, cerita pembuka, [tujuan], jumlah hantu, gangguan "jangan bergerak")
NIGHTS = [
 ("Orderan Pertama", ["Jam 23.00. Kamu Rian, kurir ojol yang lagi kejar setoran.", "Aplikasimu bunyi. Tiga orderan. Gampang, kan?"], ["Kos Bu Tini", "Pos Ronda", "Ruko Kosong"], 0, False),
 ("Pelanggan Tanpa Foto", ["Pelanggan bernama SARI memesan nasi goreng.", "Alamatnya: rumah yang terbakar 3 tahun lalu."], ["Warung Pak Jo", "Gang Melati", "Rumah Sari"], 1, False),
 ("Jangan Menoleh", ["Satpam berpesan: kalau ada bisikan, BERHENTI.", "Jangan bergerak sampai suaranya hilang."], ["Apotek 24 Jam", "Rusun Blok C", "Jembatan Tua"], 1, True),
 ("Penumpang di Jok", ["Motormu terasa berat. Spion memperlihatkan rambut panjang.", "Di aplikasi: 'Penumpang sudah naik'. Kamu tidak ambil penumpang."], ["Terminal Lama", "RS Harapan", "Makam Kamboja"], 2, True),
 ("Nasi Goreng Dingin", ["Sari pesan lagi. Catatannya: 'Dulu kamu tidak datang.'", "Tiga tahun lalu... kamu pernah membatalkan satu orderan."], ["Warung Pak Jo", "Pos Damkar", "Rumah Sari", "Kantor Ojol"], 2, True),
 ("Berkas Lama", ["Malam kebakaran itu Sari menunggu obat untuk adiknya.", "Cari jejaknya. Jangan sampai mereka menemukanmu."], ["Kantor Ojol", "Apotek 24 Jam", "SD Negeri 4", "Rumah Nenek"], 3, True),
 ("Adik yang Selamat", ["Adik Sari masih hidup. Namanya Dimas.", "Antarkan surat kakaknya sebelum jam 05.00."], ["Rumah Nenek", "Masjid Al-Ikhlas", "Panti Asuhan", "Rusun Blok C"], 3, True),
 ("Antaran Terakhir", ["Obat yang tidak pernah sampai. Malam ini kamu antar.", "Semua yang gentayangan ingin menghentikanmu."], ["Apotek 24 Jam", "Jembatan Tua", "Makam Kamboja", "Panti Asuhan", "Rumah Sari"], 4, True),
]
ENDING = ["Sari berdiri di depan pintu. Kali ini ia tersenyum.", "'Terima kasih, Mas. Akhirnya sampai.'",
          "Aplikasimu bunyi: bintang 5. Pelanggan: SARI.", "TAMAT. Sampai rumah, jok motormu masih terasa hangat..."]

def road(x, y):
    c, r = int(x // T), int(y // T)
    return 0 <= c < COLS and 0 <= r < ROWS and (c % 4 == 0 or r % 4 == 0)

def can(x, y, rad=14):
    return all(road(x + i, y + j) for i in (-rad, rad) for j in (-rad, rad))

def node():
    """titik persimpangan acak"""
    return ((random.randrange(0, COLS, 4) + .5) * T, (random.randrange(0, ROWS, 4) + .5) * T)

def far_node(p, d=700):
    while True:
        n = node()
        if math.dist(n, p) > d: return n

def tone(freq, dur, vol=.3, noise=0):
    try:
        rate = pygame.mixer.get_init()[0]; ch = pygame.mixer.get_init()[2]
        buf = array.array("h")
        for i in range(int(rate * dur)):
            v = math.sin(2 * math.pi * freq * i / rate) * (1 - noise) + random.uniform(-1, 1) * noise
            buf.extend([int(v * vol * 32000 * min(1, (dur - i / rate) * 8))] * ch)
        return pygame.mixer.Sound(buffer=buf.tobytes())
    except Exception:
        return None

class Game:
    def __init__(self):
        pygame.mixer.pre_init(22050, -16, 1, 512)
        pygame.init()
        self.screen = pygame.display.set_mode((W, H), pygame.SCALED | pygame.RESIZABLE)
        pygame.display.set_caption("Kurir Tengah Malam")
        self.font = pygame.font.Font(None, 30); self.big = pygame.font.Font(None, 72)
        self.clock = pygame.time.Clock()
        self.snd = {"jerit": tone(700, .7, .5, .6), "bisik": tone(120, 1.5, .4, .8),
                    "ok": tone(880, .15), "dengung": tone(55, 2, .15, .1)}
        try: self.night = min(int(json.load(open(SAVE))["malam"]), len(NIGHTS) - 1)
        except Exception: self.night = 0
        self.state = "menu"; self.lines = []; self.hum = 0
        self.dark = pygame.Surface((W, H), pygame.SRCALPHA)

    def play(self, k):
        if self.snd.get(k): self.snd[k].play()

    def save(self):
        try: json.dump({"malam": self.night}, open(SAVE, "w"))
        except OSError: pass

    def story(self):
        t, lines = NIGHTS[self.night][0], NIGHTS[self.night][1]
        self.lines = [f"MALAM {self.night + 1}: {t}", *lines, "", "Antar semua orderan sebelum 05.00.",
                      "Ambil jeriken (merah) untuk bensin, baterai (kuning) untuk senter."]
        self.state = "story"

    def start(self):
        self.pos = [(16.5) * T, (12.5) * T]; self.face = 0
        self.stops = list(NIGHTS[self.night][2]); self.idx = 0
        self.target = far_node(self.pos)
        self.fuel = self.batt = 100.0; self.lives = 3; self.t = 0.0; self.safe = 3.0
        self.ghosts = [list(far_node(self.pos, 900)) for _ in range(NIGHTS[self.night][3])]
        self.items = [(k, *node()) for k in ["bensin"] * 7 + ["baterai"] * 5]
        self.whisper = 0; self.next_whisper = random.uniform(20, 35)
        self.msg, self.msgt, self.flash = "Orderan masuk!", 3, 0
        self.state = "play"

    def hurt(self, why):
        self.lives -= 1; self.flash = 1.0; self.safe = 3.0; self.msg, self.msgt = why, 3
        self.play("jerit")
        self.ghosts = [list(far_node(self.pos, 900)) for _ in self.ghosts]
        if self.lives <= 0: self.lose("Kamu hilang. Motormu ditemukan menyala di kuburan.")

    def lose(self, why):
        self.lines = ["GAGAL", why, "", "Ketuk untuk ulangi malam ini."]; self.state = "story"

    def update(self, dt):
        self.t += dt; self.msgt -= dt; self.safe -= dt; self.flash = max(0, self.flash - dt)
        self.hum -= dt
        if self.hum <= 0: self.play("dengung"); self.hum = 4
        k = pygame.key.get_pressed()
        dx = (k[pygame.K_d] or k[pygame.K_RIGHT]) - (k[pygame.K_a] or k[pygame.K_LEFT])
        dy = (k[pygame.K_s] or k[pygame.K_DOWN]) - (k[pygame.K_w] or k[pygame.K_UP])
        if pygame.mouse.get_pressed()[0]:
            mx, my = pygame.mouse.get_pos()
            mx, my = mx - W / 2, my - H / 2
            if math.hypot(mx, my) > 30:
                m = max(abs(mx), abs(my)); dx, dy = mx / m, my / m
        moving = bool(dx or dy)
        if moving:
            n = math.hypot(dx, dy); spd = 230 if self.fuel > 0 else 80
            sx, sy = dx / n * spd * dt, dy / n * spd * dt
            if can(self.pos[0] + sx, self.pos[1]): self.pos[0] += sx
            if can(self.pos[0], self.pos[1] + sy): self.pos[1] += sy
            self.face = math.atan2(dy, dx); self.fuel = max(0, self.fuel - 1.3 * dt)
        self.batt = max(0, self.batt - .8 * dt)
        # bisikan: harus diam
        if NIGHTS[self.night][4]:
            self.next_whisper -= dt
            if self.next_whisper <= 0 and self.whisper <= 0:
                self.whisper = 5; self.next_whisper = random.uniform(25, 45); self.play("bisik")
        if self.whisper > 0:
            self.whisper -= dt
            if self.whisper < 3.5 and moving:
                self.whisper = 0; self.hurt("Kamu bergerak. Dia melihatmu.")
        # hantu mengejar (berhenti saat bisikan)
        for g in self.ghosts:
            d = math.dist(g, self.pos)
            if self.whisper > 0 or self.safe > 0: continue
            spd = 75 + self.night * 9 if d < 550 else 130
            g[0] += (self.pos[0] - g[0]) / (d or 1) * spd * dt
            g[1] += (self.pos[1] - g[1]) / (d or 1) * spd * dt
            if d < 28: self.hurt("Tangan dingin mencekikmu!"); break
        if self.state != "play": return
        for it in self.items[:]:
            if math.dist(it[1:], self.pos) < 32:
                self.items.remove(it); self.play("ok")
                if it[0] == "bensin": self.fuel = min(100, self.fuel + 40)
                else: self.batt = min(100, self.batt + 50)
        if math.dist(self.target, self.pos) < 40:
            self.play("ok"); self.msg, self.msgt = f"Terkirim: {self.stops[self.idx]}", 3; self.idx += 1
            if self.idx < len(self.stops): self.target = far_node(self.pos)
            elif self.night == len(NIGHTS) - 1:
                self.lines = ENDING + ["", "Ketuk untuk ke menu."]; self.night = 0; self.save(); self.state = "story"
            else:
                self.night += 1; self.save(); self.story()
        if self.t > 300: self.lose("Jam 05.00. Orderan hangus, dan 'mereka' menagih.")

    def text(self, s, pos, color=(230, 230, 230), font=None, center=False):
        img = (font or self.font).render(s, True, color)
        self.screen.blit(img, img.get_rect(center=pos) if center else pos)

    def draw(self):
        s = self.screen; s.fill((12, 14, 18))
        cx, cy = self.pos[0] - W / 2, self.pos[1] - H / 2
        for c in range(int(cx // T), int((cx + W) // T) + 1):
            for r in range(int(cy // T), int((cy + H) // T) + 1):
                x, y = c * T - cx, r * T - cy
                if road(c * T, r * T):
                    pygame.draw.rect(s, (70, 72, 78), (x, y, T, T))
                    if (c + r) % 2: pygame.draw.circle(s, (170, 160, 90), (x + T / 2, y + T / 2), 4)
                elif 0 <= c < COLS and 0 <= r < ROWS:
                    n = (c * 37 + r * 91) % 5
                    pygame.draw.rect(s, (38 + n * 7, 30 + n * 3, 45), (x + 5, y + 5, T - 10, T - 10))
                    if n < 2: pygame.draw.rect(s, (190, 160, 70), (x + 20, y + 24, 12, 14))
        for kind, x, y in self.items:
            pygame.draw.rect(s, (200, 50, 40) if kind == "bensin" else (230, 210, 50), (x - cx - 9, y - cy - 12, 18, 24), border_radius=4)
        tx, ty = self.target[0] - cx, self.target[1] - cy
        pygame.draw.circle(s, (60, 230, 110), (tx, ty), 26 + math.sin(self.t * 5) * 5, 4)
        px, py = W / 2, H / 2; f = self.face
        fx, fy = math.cos(f), math.sin(f)
        pygame.draw.line(s, (20, 20, 20), (px - fx * 22, py - fy * 22), (px + fx * 22, py + fy * 22), 12)
        pygame.draw.circle(s, (30, 160, 70), (px, py), 13)
        pygame.draw.circle(s, (200, 220, 200), (px + fx * 4, py + fy * 4), 7)
        # gelap + senter
        self.dark.fill((0, 0, 0, 248))
        reach = 120 + self.batt * 1.6
        if random.random() < .02: reach *= .5
        for i in range(5):
            a, ln = 248 - (i + 1) * 45, 1 - i * .11
            pts = [(px, py)] + [(px + math.cos(f + j / 8 * .55) * reach * ln * 1.6, py + math.sin(f + j / 8 * .55) * reach * ln * 1.6) for j in range(-8, 9)]
            pygame.draw.polygon(self.dark, (0, 0, 0, a), pts)
            pygame.draw.circle(self.dark, (0, 0, 0, a), (px, py), 85 - i * 9)
        s.blit(self.dark, (0, 0))
        for g in self.ghosts:
            x, y = g[0] - cx, g[1] - cy + math.sin(self.t * 4) * 4
            if math.dist((x, y), (px, py)) < 380:
                pygame.draw.ellipse(s, (205, 210, 215), (x - 16, y - 28, 32, 56))
                pygame.draw.ellipse(s, (10, 10, 10), (x - 18, y - 32, 36, 22))
                for e in (-6, 6): pygame.draw.circle(s, (220, 0, 0), (x + e, y - 8), 3)
        # panah tujuan
        a = math.atan2(self.target[1] - self.pos[1], self.target[0] - self.pos[0])
        ax, ay = px + math.cos(a) * 120, py + math.sin(a) * 120
        pygame.draw.polygon(s, (60, 230, 110), [(ax + math.cos(a + d) * r, ay + math.sin(a + d) * r) for d, r in ((0, 16), (2.5, 11), (-2.5, 11))])
        mins = int(23 * 60 + self.t * 1.2) % 1440
        self.text(f"{mins // 60:02d}:{mins % 60:02d}   Jam asli {time.strftime('%H:%M')}", (12, 10))
        self.text(f"Bensin {int(self.fuel)}%  Senter {int(self.batt)}%  Nyawa {self.lives}", (12, 36))
        self.text(f"Antar ({self.idx + 1}/{len(self.stops)}): {self.stops[min(self.idx, len(self.stops) - 1)]}", (12, 62), (110, 240, 150))
        if self.msgt > 0: self.text(self.msg, (W / 2, H - 50), center=True)
        if self.whisper > 0: self.text("...JANGAN BERGERAK...", (W / 2, 130), (255, 50, 50), self.big, True)
        if self.flash > 0:
            s.fill((int(150 * self.flash), 0, 0), special_flags=pygame.BLEND_RGB_ADD)
            pygame.draw.circle(s, (225, 225, 225), (W / 2, H / 2), 170 * self.flash)
            for e in (-55, 55): pygame.draw.circle(s, (0, 0, 0), (W / 2 + e * self.flash, H / 2 - 30), 38 * self.flash)
            pygame.draw.ellipse(s, (0, 0, 0), (W / 2 - 35 * self.flash, H / 2 + 20, 70 * self.flash, 110 * self.flash))

    def run(self):
        running = True
        while running:
            dt = min(self.clock.tick(60) / 1000, .05)
            for e in pygame.event.get():
                if e.type == pygame.QUIT or (e.type == pygame.KEYDOWN and e.key == pygame.K_ESCAPE): running = False
                elif e.type == pygame.MOUSEBUTTONDOWN or (e.type == pygame.KEYDOWN and e.key == pygame.K_RETURN):
                    if self.state == "menu": self.story()
                    elif self.state == "story":
                        if self.lines[-1].endswith("menu."): self.state = "menu"
                        elif self.lines[0] == "GAGAL": self.start()
                        else: self.start()
            if self.state == "play":
                self.update(dt)
            if self.state == "play":
                self.draw()
            else:
                self.screen.fill((5, 0, 0))
                if self.state == "menu":
                    self.text("KURIR TENGAH MALAM", (W / 2, 180), (210, 30, 30), self.big, True)
                    self.text(f"Sekarang jam {time.strftime('%H:%M')}. Yakin mau narik?", (W / 2, 260), center=True)
                    self.text(f"Ketuk / Enter - mulai Malam {self.night + 1}", (W / 2, 340), center=True)
                else:
                    for i, line in enumerate(self.lines):
                        self.text(line, (W / 2, 120 + i * 40), center=True)
                    self.text("(ketuk untuk lanjut)", (W / 2, H - 40), (120, 120, 120), center=True)
            pygame.display.flip()
        pygame.quit()

if __name__ == "__main__":
    Game().run()
