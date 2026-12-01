package com.example.huellario.ui.components.pets

import androidx.compose.ui.graphics.Color

// Archivo generado a partir de la hoja de personajes del boceto (Pet.dc.html).
// Cada especie es un árbol de grupos animados y figuras en un lienzo de 200 x 220.
internal fun buildPetArt(species: PetSpecies): List<PetNode> = when (species) {
    PetSpecies.GATO -> listOf(
    oval(100f, 209f, 58f, 6f, shadow = true),
    g(PetAnim.BREATHE,
      g(PetAnim.SWISH,
        path("M78 204 C38 206 20 176 28 146 C32 130 46 126 50 138 C52 146 44 152 44 164 C44 184 58 194 82 192 Z", fill = Color(0xFFF2A54A), stroke = Color(0xFF6A4632), strokeWidth = 3.2f),
        path("M33 150 L43 154 M30 168 L42 168 M37 184 L47 180", stroke = Color(0xFFD9822B), strokeWidth = 3.4f)
      ),
      path("M74 116 C58 146 54 184 62 206 L140 206 C148 184 144 146 128 116 Z", fill = Color(0xFFF2A54A), stroke = Color(0xFF6A4632), strokeWidth = 3.2f),
      path("M132 150 C126 156 126 164 132 170 M137 178 C131 182 131 190 135 196", stroke = Color(0xFFD9822B), strokeWidth = 3.4f),
      path("M87 116 C79 140 81 176 89 205 L113 205 C121 176 121 140 113 116 Z", fill = Color(0xFFFFF4E2)),
      path("M84 150 C80 172 80 194 82 206 L100 206 C100 190 100 170 98 150", fill = Color(0xFFFFF4E2), stroke = Color(0xFF6A4632), strokeWidth = 3.2f),
      path("M102 150 C100 170 100 190 100 206 L118 206 C120 194 120 172 116 150", fill = Color(0xFFFFF4E2), stroke = Color(0xFF6A4632), strokeWidth = 3.2f),
      path("M88 206 L88 201 M94 206 L94 201 M106 206 L106 201 M112 206 L112 201", stroke = Color(0xFF6A4632), strokeWidth = 2.4f),
      g(PetAnim.TILT,
        path("M66 76 L60 28 L96 54 Z", fill = Color(0xFFF2A54A), stroke = Color(0xFF6A4632), strokeWidth = 3.2f),
        path("M68 66 L65 40 L86 55 Z", fill = Color(0xFFF5A3A8)),
        path("M134 76 L142 28 L104 54 Z", fill = Color(0xFFF2A54A), stroke = Color(0xFF6A4632), strokeWidth = 3.2f),
        path("M132 66 L136 40 L114 55 Z", fill = Color(0xFFF5A3A8)),
        path("M62 84 C60 60 78 48 100 48 C122 48 140 60 138 84 C142 94 136 104 128 108 C118 116 108 118 100 118 C92 118 82 116 72 108 C64 104 58 94 62 84 Z", fill = Color(0xFFF2A54A), stroke = Color(0xFF6A4632), strokeWidth = 3.2f),
        path("M80 98 C80 88 90 86 100 90 C110 86 120 88 120 98 C120 110 110 116 100 116 C90 116 80 110 80 98 Z", fill = Color(0xFFFFF4E2)),
        path("M92 54 L94 64 M100 52 L100 64 M108 54 L106 64 M64 88 L72 88 M136 88 L128 88", stroke = Color(0xFFD9822B), strokeWidth = 3.4f),
        oval(78f, 97f, 6f, 3.5f, fill = Color(0xFFF7A1A1), alpha = 0.75f),
        oval(122f, 97f, 6f, 3.5f, fill = Color(0xFFF7A1A1), alpha = 0.75f),
        g(PetAnim.EYES_CLOSED,
          path("M80 82 Q86 88 92 82 M108 82 Q114 88 120 82", stroke = Color(0xFF6A4632), strokeWidth = 2.4f)
        ),
        g(PetAnim.EYES_OPEN,
          oval(86f, 83f, 4.5f, 5.5f, fill = Color(0xFF4E3224)),
          oval(114f, 83f, 4.5f, 5.5f, fill = Color(0xFF4E3224)),
          oval(87.6f, 81f, 1.6f, 1.6f, fill = Color(0xFFFFFFFF)),
          oval(115.6f, 81f, 1.6f, 1.6f, fill = Color(0xFFFFFFFF))
        ),
        path("M96 92 L104 92 L100 97 Z", fill = Color(0xFFF5A3A8), stroke = Color(0xFF6A4632), strokeWidth = 2.0f),
        path("M94 101 Q97 105 100 101 Q103 105 106 101", stroke = Color(0xFF6A4632), strokeWidth = 2.4f),
        path("M62 96 L42 92 M62 102 L44 105 M138 96 L158 92 M138 102 L156 105", stroke = Color(0xFF6A4632), strokeWidth = 1.6f)
      ),
      g(PetAnim.MARKS,
        path("M156 44 L164 36 M160 54 L170 50 M158 64 L166 66", stroke = Color(0xFF6A4632), strokeWidth = 2.4f)
      )
    )
    )
    PetSpecies.PERRO -> listOf(
    oval(100f, 209f, 58f, 6f, shadow = true),
    g(PetAnim.BREATHE,
      g(PetAnim.WAGTAIL,
        path("M76 200 C44 204 30 178 36 156 C40 142 52 140 54 150 C56 160 48 166 52 178 C56 188 66 192 80 190 Z", fill = Color(0xFFFFFBF5), stroke = Color(0xFF6A4632), strokeWidth = 3.2f),
        path("M40 162 L46 163 M38 177 L45 176", stroke = Color(0xFF6A4632), strokeWidth = 1.8f)
      ),
      path("M72 116 C56 146 54 184 62 206 L140 206 C148 184 146 146 130 116 Z", fill = Color(0xFFFFFBF5), stroke = Color(0xFF6A4632), strokeWidth = 3.2f),
      path("M124 134 C138 142 146 168 138 190 C128 180 120 160 124 134 Z", fill = Color(0xFFC98446), stroke = Color(0xFF6A4632), strokeWidth = 3.2f),
      path("M84 150 C80 172 80 194 82 206 L100 206 C100 190 100 170 98 150", fill = Color(0xFFFFFBF5), stroke = Color(0xFF6A4632), strokeWidth = 3.2f),
      path("M102 150 C100 170 100 190 100 206 L118 206 C120 194 120 172 116 150", fill = Color(0xFFFFFBF5), stroke = Color(0xFF6A4632), strokeWidth = 3.2f),
      path("M88 206 L88 201 M94 206 L94 201 M106 206 L106 201 M112 206 L112 201", stroke = Color(0xFF6A4632), strokeWidth = 2.4f),
      path("M74 110 Q100 124 126 110 L128 118 Q100 134 72 118 Z", fill = Color(0xFFD9534A), stroke = Color(0xFF6A4632), strokeWidth = 3.2f),
      oval(100f, 133f, 8f, 8f, fill = Color(0xFFF2B640), stroke = Color(0xFF6A4632), strokeWidth = 3.2f),
      g(PetAnim.NONE,
        oval(100f, 135f, 2.8f, 2.2f, fill = Color(0xFFC98446)),
        oval(96.8f, 131f, 1.2f, 1.2f, fill = Color(0xFFC98446)),
        oval(100f, 130f, 1.2f, 1.2f, fill = Color(0xFFC98446)),
        oval(103.2f, 131f, 1.2f, 1.2f, fill = Color(0xFFC98446))
      ),
      g(PetAnim.TILT,
        path("M68 78 C66 56 82 44 100 44 C118 44 134 56 132 78 C132 100 118 112 100 112 C82 112 68 100 68 78 Z", fill = Color(0xFFFFFBF5), stroke = Color(0xFF6A4632), strokeWidth = 3.2f),
        path("M70 76 C69 58 81 47 96 46 L96 60 C94 68 90 74 84 76 C80 75 75 75 70 76 Z", fill = Color(0xFFC98446)),
        path("M130 76 C131 58 119 47 104 46 L104 60 C106 68 110 74 116 76 C120 75 125 75 130 76 Z", fill = Color(0xFFC98446)),
        oval(80f, 93f, 6f, 3.5f, fill = Color(0xFFF7A1A1), alpha = 0.75f),
        oval(120f, 93f, 6f, 3.5f, fill = Color(0xFFF7A1A1), alpha = 0.75f),
        g(PetAnim.EYES_CLOSED,
          path("M82 78 Q88 84 94 78 M106 78 Q112 84 118 78", stroke = Color(0xFF6A4632), strokeWidth = 2.4f)
        ),
        g(PetAnim.EYES_OPEN,
          oval(88f, 79f, 4.5f, 5.5f, fill = Color(0xFF4E3224)),
          oval(112f, 79f, 4.5f, 5.5f, fill = Color(0xFF4E3224)),
          oval(89.6f, 77f, 1.6f, 1.6f, fill = Color(0xFFFFFFFF)),
          oval(113.6f, 77f, 1.6f, 1.6f, fill = Color(0xFFFFFFFF))
        ),
        oval(100f, 89f, 6f, 4.5f, fill = Color(0xFF4E3224)),
        path("M100 93 L100 97 M93 98 Q96.5 102 100 98 Q103.5 102 107 98", stroke = Color(0xFF6A4632), strokeWidth = 2.4f),
        g(PetAnim.EAR_L,
          path("M74 56 C52 52 40 84 46 112 C50 128 68 126 72 110 C76 94 78 74 82 62 Z", fill = Color(0xFFC98446), stroke = Color(0xFF6A4632), strokeWidth = 3.2f)
        ),
        g(PetAnim.EAR_R,
          path("M126 56 C148 52 160 84 154 112 C150 128 132 126 128 110 C124 94 122 74 118 62 Z", fill = Color(0xFFC98446), stroke = Color(0xFF6A4632), strokeWidth = 3.2f)
        )
      ),
      g(PetAnim.MARKS,
        path("M150 36 L158 28 M156 46 L166 42 M154 56 L162 58", stroke = Color(0xFF6A4632), strokeWidth = 2.4f)
      )
    )
    )
    PetSpecies.AVE -> listOf(
    oval(100f, 209f, 58f, 6f, shadow = true),
    g(PetAnim.HOP2,
      path("M92 192 L88 206 M82 206 L94 206 M108 192 L110 206 M104 206 L116 206", stroke = Color(0xFFE0863A), strokeWidth = 3.0f),
      path("M116 168 L172 202 L164 210 L108 184 Z", fill = Color(0xFF5BA8E6), stroke = Color(0xFF6A4632), strokeWidth = 3.2f),
      g(PetAnim.CREST,
        path("M100 48 C94 28 104 12 114 14 C106 22 106 32 110 40 C112 28 124 22 130 28 C120 32 116 42 114 50 Z", fill = Color(0xFFFAD54A), stroke = Color(0xFF6A4632), strokeWidth = 3.2f)
      ),
      path("M82 78 C78 56 92 42 108 44 C124 46 132 62 128 82 C136 106 134 150 120 180 C112 196 92 198 84 186 C70 160 72 110 82 78 Z", fill = Color(0xFFFAD54A), stroke = Color(0xFF6A4632), strokeWidth = 3.2f),
      path("M90 112 Q96 116 102 112 M88 128 Q94 132 100 128 M92 144 Q98 148 104 144", stroke = Color(0xFF6A4632), strokeWidth = 1.8f),
      g(PetAnim.FLUTTER,
        path("M112 96 C130 102 138 140 128 174 L118 178 C104 158 100 124 112 96 Z", fill = Color(0xFF5BA8E6), stroke = Color(0xFF6A4632), strokeWidth = 3.2f),
        path("M114 118 L126 124 M112 136 L126 142 M114 154 L126 160", stroke = Color(0xFF6A4632), strokeWidth = 1.8f)
      ),
      oval(94f, 75f, 8f, 6f, fill = Color(0xFFF59A5A)),
      path("M82 60 C70 56 62 66 66 80 C70 76 76 72 82 70 Z", fill = Color(0xFFF5A04A), stroke = Color(0xFF6A4632), strokeWidth = 3.2f),
      g(PetAnim.EYES_CLOSED,
        path("M88 60 Q93 65 98 60", stroke = Color(0xFF6A4632), strokeWidth = 2.4f)
      ),
      g(PetAnim.EYES_OPEN,
        oval(93f, 61f, 3.8f, 4.6f, fill = Color(0xFF4E3224)),
        oval(94.4f, 59.4f, 1.3f, 1.3f, fill = Color(0xFFFFFFFF))
      ),
      g(PetAnim.MARKS,
        path("M148 40 L156 32 M152 50 L162 46 M150 60 L158 62", stroke = Color(0xFF6A4632), strokeWidth = 2.4f)
      )
    )
    )
    PetSpecies.HAMSTER -> listOf(
    oval(100f, 209f, 58f, 6f, shadow = true),
    g(PetAnim.BREATHE,
      oval(72f, 60f, 13f, 13f, fill = Color(0xFFF0B060), stroke = Color(0xFF6A4632), strokeWidth = 3.2f),
      oval(72f, 60f, 7f, 7f, fill = Color(0xFFF5A3A8)),
      oval(128f, 60f, 13f, 13f, fill = Color(0xFFF0B060), stroke = Color(0xFF6A4632), strokeWidth = 3.2f),
      oval(128f, 60f, 7f, 7f, fill = Color(0xFFF5A3A8)),
      path("M60 114 C54 74 76 52 100 52 C124 52 146 74 140 114 C146 158 132 202 100 204 C68 202 54 158 60 114 Z", fill = Color(0xFFF0B060), stroke = Color(0xFF6A4632), strokeWidth = 3.2f),
      path("M74 130 C72 110 84 100 100 100 C116 100 128 110 126 130 C130 162 120 198 100 200 C80 198 70 162 74 130 Z", fill = Color(0xFFFFF4E2)),
      path("M76 90 C78 76 90 70 100 70 C110 70 122 76 124 90 C122 104 112 110 100 110 C88 110 78 104 76 90 Z", fill = Color(0xFFFFF4E2)),
      oval(84f, 205f, 11f, 5f, fill = Color(0xFFF5A3A8), stroke = Color(0xFF6A4632), strokeWidth = 3.2f),
      oval(116f, 205f, 11f, 5f, fill = Color(0xFFF5A3A8), stroke = Color(0xFF6A4632), strokeWidth = 3.2f),
      g(PetAnim.PAWS2,
        oval(88f, 126f, 7f, 6f, fill = Color(0xFFF5A3A8), stroke = Color(0xFF6A4632), strokeWidth = 3.2f),
        oval(112f, 126f, 7f, 6f, fill = Color(0xFFF5A3A8), stroke = Color(0xFF6A4632), strokeWidth = 3.2f)
      ),
      oval(80f, 99f, 6f, 3.5f, fill = Color(0xFFF7A1A1), alpha = 0.75f),
      oval(120f, 99f, 6f, 3.5f, fill = Color(0xFFF7A1A1), alpha = 0.75f),
      g(PetAnim.EYES_CLOSED,
        path("M82 85 Q88 91 94 85 M106 85 Q112 91 118 85", stroke = Color(0xFF6A4632), strokeWidth = 2.4f)
      ),
      g(PetAnim.EYES_OPEN,
        oval(88f, 86f, 4.5f, 5.5f, fill = Color(0xFF4E3224)),
        oval(112f, 86f, 4.5f, 5.5f, fill = Color(0xFF4E3224)),
        oval(89.6f, 84f, 1.6f, 1.6f, fill = Color(0xFFFFFFFF)),
        oval(113.6f, 84f, 1.6f, 1.6f, fill = Color(0xFFFFFFFF))
      ),
      g(PetAnim.TWITCH,
        path("M96 95 L104 95 L100 99 Z", fill = Color(0xFFF5A3A8), stroke = Color(0xFF6A4632), strokeWidth = 2.0f)
      ),
      path("M95 102 Q97.5 105 100 102 Q102.5 105 105 102", stroke = Color(0xFF6A4632), strokeWidth = 2.4f),
      path("M74 97 L56 93 M74 103 L58 107 M126 97 L144 93 M126 103 L142 107", stroke = Color(0xFF6A4632), strokeWidth = 1.6f),
      g(PetAnim.MARKS,
        path("M150 50 L158 42 M154 60 L164 56 M152 70 L160 72", stroke = Color(0xFF6A4632), strokeWidth = 2.4f)
      )
    )
    )
    PetSpecies.CONEJO -> listOf(
    oval(100f, 209f, 58f, 6f, shadow = true),
    g(PetAnim.HOP2,
      oval(144f, 192f, 13f, 13f, fill = Color(0xFFFFFBF5), stroke = Color(0xFF6A4632), strokeWidth = 3.2f),
      path("M74 104 C58 146 56 186 66 206 L136 206 C146 186 144 146 126 104 Z", fill = Color(0xFFFFFBF5), stroke = Color(0xFF6A4632), strokeWidth = 3.2f),
      oval(84f, 204f, 14f, 6f, fill = Color(0xFFFFFBF5), stroke = Color(0xFF6A4632), strokeWidth = 3.2f),
      oval(116f, 204f, 14f, 6f, fill = Color(0xFFFFFBF5), stroke = Color(0xFF6A4632), strokeWidth = 3.2f),
      g(PetAnim.TILT,
        g(PetAnim.REAR_L,
          path("M86 66 C72 34 72 4 84 4 C98 4 100 40 96 68 Z", fill = Color(0xFFFFFBF5), stroke = Color(0xFF6A4632), strokeWidth = 3.2f),
          path("M85 58 C78 36 78 14 84 14 C91 14 92 38 91 60 Z", fill = Color(0xFFF5A3A8))
        ),
        g(PetAnim.REAR_R,
          path("M106 68 C110 34 126 8 138 12 C148 18 134 48 116 72 Z", fill = Color(0xFFFFFBF5), stroke = Color(0xFF6A4632), strokeWidth = 3.2f),
          path("M110 60 C114 38 126 20 134 20 C140 24 128 46 116 64 Z", fill = Color(0xFFF5A3A8))
        ),
        path("M70 90 C68 70 82 60 100 60 C118 60 132 70 130 90 C130 108 116 118 100 118 C84 118 70 108 70 90 Z", fill = Color(0xFFFFFBF5), stroke = Color(0xFF6A4632), strokeWidth = 3.2f),
        oval(80f, 100f, 6f, 3.5f, fill = Color(0xFFF7A1A1), alpha = 0.75f),
        oval(120f, 100f, 6f, 3.5f, fill = Color(0xFFF7A1A1), alpha = 0.75f),
        g(PetAnim.EYES_CLOSED,
          path("M82 86 Q88 92 94 86 M106 86 Q112 92 118 86", stroke = Color(0xFF6A4632), strokeWidth = 2.4f)
        ),
        g(PetAnim.EYES_OPEN,
          oval(88f, 87f, 4.5f, 5.5f, fill = Color(0xFF4E3224)),
          oval(112f, 87f, 4.5f, 5.5f, fill = Color(0xFF4E3224)),
          oval(89.6f, 85f, 1.6f, 1.6f, fill = Color(0xFFFFFFFF)),
          oval(113.6f, 85f, 1.6f, 1.6f, fill = Color(0xFFFFFFFF))
        ),
        g(PetAnim.TWITCH,
          path("M96 97 L104 97 L100 101 Z", fill = Color(0xFFF5A3A8), stroke = Color(0xFF6A4632), strokeWidth = 2.0f)
        ),
        path("M95 104 Q97.5 107 100 104 Q102.5 107 105 104", stroke = Color(0xFF6A4632), strokeWidth = 2.4f),
        path("M72 100 L54 96 M72 106 L56 110 M128 100 L146 96 M128 106 L144 110", stroke = Color(0xFF6A4632), strokeWidth = 1.6f)
      ),
      g(PetAnim.MARKS,
        path("M152 60 L160 52 M156 70 L166 66 M154 80 L162 82", stroke = Color(0xFF6A4632), strokeWidth = 2.4f)
      )
    )
    )
}
