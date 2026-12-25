// Modified for HiteshMusic by hiteshkuber.
/*
 * SimpMusic - https://github.com/maxrave-dev/SimpMusic
 * Copyright (C) 2023-present maxrave-dev and contributors
 *
 * Licensed under the GNU General Public License v3.0 with additional terms
 * under section 7 (see the LICENSE file). In short:
 * - Do not use this code in closed-source or non-GPL software. Any software
 *   that includes it and is distributed must be released, with its full
 *   source code, under the GPL v3.
 * - Keep this notice intact and show "Based on SimpMusic by maxrave-dev"
 *   in the app's About or Credits screen.
 * - Give modified versions a different name, application ID and icon, and do
 *   not use the SimpMusic name or logo.
 * - Do not use this code to train, fine-tune or evaluate AI models.
 *
 * Violations will be reported, including DMCA takedown notices to the
 * hosting service or app store.
 */

package com.maxrave.simpmusic.ui.screen.home

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.PathParser

internal class ProfilePet(val name: String, val animal: String, val backdrop: Color, vararg layers: Pair<Color, String>) {
    val drawing by lazy { layers.map { (color, path) -> color to PathParser().parsePathString(path).toPath() } }
}

// Original HiteshMusic artwork in a 100 × 100 viewport. Names are stable local profile IDs.
internal val profilePets = listOf(
    ProfilePet("Mochi", "cat", Color(0xFFADDCC7),
        Color(0xFFFFBF67) to "M15,54Q11,13 19,15Q29,16 41,33L59,33Q73,16 81,15Q89,13 85,54Z",
        Color(0xFFFF8B87) to "M20,45L20,23L35,34ZM80,45L80,23L65,34Z",
        Color(0xFFFFBF67) to "M14,60C14,40 30,26 50,26C70,26 86,40 86,60C86,79 69,87 50,87C31,87 14,79 14,60Z",
        Color(0xFFEE8C45) to "M39,28Q42,40 46,27L48,26Q50,48 54,26L55,26Q60,40 62,28Q50,24 39,28Z",
        Color(0xFFFFF5DE) to "M34,68a16,11 0 1,0 32,0a16,11 0 1,0 -32,0Z",
        Color(0xFFFF97A4) to "M20,64a6,3 0 1,0 12,0a6,3 0 1,0 -12,0Z",
        Color(0xFFFF97A4) to "M68,64a6,3 0 1,0 12,0a6,3 0 1,0 -12,0Z",
        Color(0xFF38283B) to "M31,56a4,5 0 1,0 8,0a4,5 0 1,0 -8,0Z",
        Color(0xFF38283B) to "M61,56a4,5 0 1,0 8,0a4,5 0 1,0 -8,0Z",
        Color(0xFFFFFFFF) to "M32.6,54a1.4,1.4 0 1,0 2.8,0a1.4,1.4 0 1,0 -2.8,0Z",
        Color(0xFFFFFFFF) to "M64.6,54a1.4,1.4 0 1,0 2.8,0a1.4,1.4 0 1,0 -2.8,0Z",
        Color(0xFF38283B) to "M46,62Q46,60 50,60Q54,60 54,62Q50,69 46,62Z",
        Color(0xFF38283B) to "M43,65Q46,68 50,64Q54,68 57,65Q56,72 50,68Q44,72 43,65Z",
        Color(0xFFFFFFFF) to "M10,29q1,5 5,6q-4,1 -5,6q-1,-5 -5,-6q4,-1 5,-6Z",
    ),
    ProfilePet("Pip", "rabbit", Color(0xFFE1CDFF),
        Color(0xFFFFFBF2) to "M23,31a11,26 0 1,0 22,0a11,26 0 1,0 -22,0Z",
        Color(0xFFFFFBF2) to "M55,31a11,26 0 1,0 22,0a11,26 0 1,0 -22,0Z",
        Color(0xFFFFB3BC) to "M29,28a5,16 0 1,0 10,0a5,16 0 1,0 -10,0Z",
        Color(0xFFFFB3BC) to "M61,28a5,16 0 1,0 10,0a5,16 0 1,0 -10,0Z",
        Color(0xFFFFFBF2) to "M14,60C14,40 30,26 50,26C70,26 86,40 86,60C86,79 69,87 50,87C31,87 14,79 14,60Z",
        Color(0xFFFF97A4) to "M20,64a6,3 0 1,0 12,0a6,3 0 1,0 -12,0Z",
        Color(0xFFFF97A4) to "M68,64a6,3 0 1,0 12,0a6,3 0 1,0 -12,0Z",
        Color(0xFF38283B) to "M31,56a4,5 0 1,0 8,0a4,5 0 1,0 -8,0Z",
        Color(0xFF38283B) to "M61,56a4,5 0 1,0 8,0a4,5 0 1,0 -8,0Z",
        Color(0xFFFFFFFF) to "M32.6,54a1.4,1.4 0 1,0 2.8,0a1.4,1.4 0 1,0 -2.8,0Z",
        Color(0xFFFFFFFF) to "M64.6,54a1.4,1.4 0 1,0 2.8,0a1.4,1.4 0 1,0 -2.8,0Z",
        Color(0xFF38283B) to "M43,65Q46,68 50,64Q54,68 57,65Q56,72 50,68Q44,72 43,65Z",
        Color(0xFFF18690) to "M47,63a3,2 0 1,0 6,0a3,2 0 1,0 -6,0Z",
        Color(0xFFFFFFFF) to "M85,24q1,5 5,6q-4,1 -5,6q-1,-5 -5,-6q4,-1 5,-6Z",
    ),
    ProfilePet("Bao", "panda", Color(0xFFFFDFA2),
        Color(0xFF38283B) to "M12,31a13,13 0 1,0 26,0a13,13 0 1,0 -26,0Z",
        Color(0xFF38283B) to "M62,31a13,13 0 1,0 26,0a13,13 0 1,0 -26,0Z",
        Color(0xFFFFFCF7) to "M14,60C14,40 30,26 50,26C70,26 86,40 86,60C86,79 69,87 50,87C31,87 14,79 14,60Z",
        Color(0xFF534258) to "M24,55a11,13 0 1,0 22,0a11,13 0 1,0 -22,0Z",
        Color(0xFF534258) to "M54,55a11,13 0 1,0 22,0a11,13 0 1,0 -22,0Z",
        Color(0xFFFF97A4) to "M20,64a6,3 0 1,0 12,0a6,3 0 1,0 -12,0Z",
        Color(0xFFFF97A4) to "M68,64a6,3 0 1,0 12,0a6,3 0 1,0 -12,0Z",
        Color(0xFF38283B) to "M31,56a4,5 0 1,0 8,0a4,5 0 1,0 -8,0Z",
        Color(0xFF38283B) to "M61,56a4,5 0 1,0 8,0a4,5 0 1,0 -8,0Z",
        Color(0xFFFFFFFF) to "M32.6,54a1.4,1.4 0 1,0 2.8,0a1.4,1.4 0 1,0 -2.8,0Z",
        Color(0xFFFFFFFF) to "M64.6,54a1.4,1.4 0 1,0 2.8,0a1.4,1.4 0 1,0 -2.8,0Z",
        Color(0xFF38283B) to "M46,62Q46,60 50,60Q54,60 54,62Q50,69 46,62Z",
        Color(0xFF38283B) to "M43,65Q46,68 50,64Q54,68 57,65Q56,72 50,68Q44,72 43,65Z",
        Color(0xFF438761) to "M50,26Q50,8 68,10Q67,25 50,26ZM50,26Q36,25 36,13Q48,13 50,26Z",
    ),
    ProfilePet("Maple", "fox", Color(0xFFBBE4F8),
        Color(0xFFF07A3E) to "M15,54Q12,36 16,11Q33,17 41,32H59Q67,17 84,11Q88,36 85,54Z",
        Color(0xFF733D44) to "M20,43L20,21L35,34ZM80,43L80,21L65,34Z",
        Color(0xFFF68B48) to "M14,60C14,40 30,26 50,26C70,26 86,40 86,60C86,79 69,87 50,87C31,87 14,79 14,60Z",
        Color(0xFFFFF5DE) to "M12,55Q34,51 50,68Q66,51 88,55Q88,79 50,88Q12,79 12,55Z",
        Color(0xFFFFAAA0) to "M20,59a6,3 0 1,0 12,0a6,3 0 1,0 -12,0Z",
        Color(0xFFFFAAA0) to "M68,59a6,3 0 1,0 12,0a6,3 0 1,0 -12,0Z",
        Color(0xFF38283B) to "M32,51a4,5 0 1,0 8,0a4,5 0 1,0 -8,0Z",
        Color(0xFF38283B) to "M60,51a4,5 0 1,0 8,0a4,5 0 1,0 -8,0Z",
        Color(0xFFFFFFFF) to "M33.6,49a1.4,1.4 0 1,0 2.8,0a1.4,1.4 0 1,0 -2.8,0Z",
        Color(0xFFFFFFFF) to "M63.6,49a1.4,1.4 0 1,0 2.8,0a1.4,1.4 0 1,0 -2.8,0Z",
        Color(0xFF38283B) to "M45,66a5,4 0 1,0 10,0a5,4 0 1,0 -10,0Z",
        Color(0xFFFFFFFF) to "M49,8q1,5 5,6q-4,1 -5,6q-1,-5 -5,-6q4,-1 5,-6Z",
    ),
    ProfilePet("Clover", "frog", Color(0xFFF9CBDC),
        Color(0xFF79BF72) to "M13,39a16,16 0 1,0 32,0a16,16 0 1,0 -32,0Z",
        Color(0xFF79BF72) to "M55,39a16,16 0 1,0 32,0a16,16 0 1,0 -32,0Z",
        Color(0xFF93D675) to "M11,61a39,28 0 1,0 78,0a39,28 0 1,0 -78,0Z",
        Color(0xFFFFF5DE) to "M18,40a11,11 0 1,0 22,0a11,11 0 1,0 -22,0Z",
        Color(0xFFFFF5DE) to "M60,40a11,11 0 1,0 22,0a11,11 0 1,0 -22,0Z",
        Color(0xFF38283B) to "M24,40a5,6 0 1,0 10,0a5,6 0 1,0 -10,0Z",
        Color(0xFF38283B) to "M66,40a5,6 0 1,0 10,0a5,6 0 1,0 -10,0Z",
        Color(0xFFFFFFFF) to "M26,38a2,2 0 1,0 4,0a2,2 0 1,0 -4,0Z",
        Color(0xFFFFFFFF) to "M70,38a2,2 0 1,0 4,0a2,2 0 1,0 -4,0Z",
        Color(0xFFFF97A4) to "M16,59a7,4 0 1,0 14,0a7,4 0 1,0 -14,0Z",
        Color(0xFFFF97A4) to "M70,59a7,4 0 1,0 14,0a7,4 0 1,0 -14,0Z",
        Color(0xFFDCF598) to "M29,78a21,10 0 1,0 42,0a21,10 0 1,0 -42,0Z",
        Color(0xFF38283B) to "M34,55Q50,64 66,55Q50,71 34,55Z",
        Color(0xFFFFC954) to "M41,28L37,15L46,19L50,9L55,19L64,15L59,28Z",
    ),
    ProfilePet("Chai", "bear", Color(0xFFFADEBA),
        Color(0xFFB37049) to "M11,31a14,14 0 1,0 28,0a14,14 0 1,0 -28,0Z",
        Color(0xFFB37049) to "M61,31a14,14 0 1,0 28,0a14,14 0 1,0 -28,0Z",
        Color(0xFF794434) to "M17,31a8,8 0 1,0 16,0a8,8 0 1,0 -16,0Z",
        Color(0xFF794434) to "M67,31a8,8 0 1,0 16,0a8,8 0 1,0 -16,0Z",
        Color(0xFFD99259) to "M14,60C14,40 30,26 50,26C70,26 86,40 86,60C86,79 69,87 50,87C31,87 14,79 14,60Z",
        Color(0xFFFFF5DE) to "M34,66a16,13 0 1,0 32,0a16,13 0 1,0 -32,0Z",
        Color(0xFFFFAB94) to "M20,64a6,3 0 1,0 12,0a6,3 0 1,0 -12,0Z",
        Color(0xFFFFAB94) to "M68,64a6,3 0 1,0 12,0a6,3 0 1,0 -12,0Z",
        Color(0xFF38283B) to "M31,56a4,5 0 1,0 8,0a4,5 0 1,0 -8,0Z",
        Color(0xFF38283B) to "M61,56a4,5 0 1,0 8,0a4,5 0 1,0 -8,0Z",
        Color(0xFFFFFFFF) to "M32.6,54a1.4,1.4 0 1,0 2.8,0a1.4,1.4 0 1,0 -2.8,0Z",
        Color(0xFFFFFFFF) to "M64.6,54a1.4,1.4 0 1,0 2.8,0a1.4,1.4 0 1,0 -2.8,0Z",
        Color(0xFF38283B) to "M46,62Q46,60 50,60Q54,60 54,62Q50,69 46,62Z",
        Color(0xFF38283B) to "M43,65Q46,68 50,64Q54,68 57,65Q56,72 50,68Q44,72 43,65Z",
        Color(0xFFFFFFFF) to "M48,8q1,5 5,6q-4,1 -5,6q-1,-5 -5,-6q4,-1 5,-6Z",
    ),
    ProfilePet("Pebble", "penguin", Color(0xFFAEDAD9),
        Color(0xFF304162) to "M14,56a36,41 0 1,0 72,0a36,41 0 1,0 -72,0Z",
        Color(0xFFFFFBF1) to "M50,44C37,27 22,41 22,62Q22,90 50,91Q78,90 78,62C78,41 63,27 50,44Z",
        Color(0xFFFFB0B8) to "M20,64a6,3 0 1,0 12,0a6,3 0 1,0 -12,0Z",
        Color(0xFFFFB0B8) to "M68,64a6,3 0 1,0 12,0a6,3 0 1,0 -12,0Z",
        Color(0xFF38283B) to "M32,56a4,5 0 1,0 8,0a4,5 0 1,0 -8,0Z",
        Color(0xFF38283B) to "M60,56a4,5 0 1,0 8,0a4,5 0 1,0 -8,0Z",
        Color(0xFFFFFFFF) to "M33.6,54a1.4,1.4 0 1,0 2.8,0a1.4,1.4 0 1,0 -2.8,0Z",
        Color(0xFFFFFFFF) to "M63.6,54a1.4,1.4 0 1,0 2.8,0a1.4,1.4 0 1,0 -2.8,0Z",
        Color(0xFFFFAD32) to "M41,63Q50,55 59,63Q50,73 41,63Z",
        Color(0xFFFFFFFF) to "M82,18q1,5 5,6q-4,1 -5,6q-1,-5 -5,-6q4,-1 5,-6Z",
    ),
    ProfilePet("Biscuit", "puppy", Color(0xFFCECFFF),
        Color(0xFFFFDC96) to "M14,60C14,40 30,26 50,26C70,26 86,40 86,60C86,79 69,87 50,87C31,87 14,79 14,60Z",
        Color(0xFFA9603E) to "M31,28Q9,20 6,54C5,65 17,69 23,55ZM69,28Q91,20 94,54C95,65 83,69 77,55Z",
        Color(0xFFC18254) to "M54,53a11,14 0 1,0 22,0a11,14 0 1,0 -22,0Z",
        Color(0xFFFFF5DE) to "M35,66a15,11 0 1,0 30,0a15,11 0 1,0 -30,0Z",
        Color(0xFFFE9F99) to "M20,64a6,3 0 1,0 12,0a6,3 0 1,0 -12,0Z",
        Color(0xFFFE9F99) to "M68,64a6,3 0 1,0 12,0a6,3 0 1,0 -12,0Z",
        Color(0xFF38283B) to "M31,56a4,5 0 1,0 8,0a4,5 0 1,0 -8,0Z",
        Color(0xFF38283B) to "M61,56a4,5 0 1,0 8,0a4,5 0 1,0 -8,0Z",
        Color(0xFFFFFFFF) to "M32.6,54a1.4,1.4 0 1,0 2.8,0a1.4,1.4 0 1,0 -2.8,0Z",
        Color(0xFFFFFFFF) to "M64.6,54a1.4,1.4 0 1,0 2.8,0a1.4,1.4 0 1,0 -2.8,0Z",
        Color(0xFFEE7484) to "M46,66V71Q50,79 54,71V66Z",
        Color(0xFF38283B) to "M46,62Q46,60 50,60Q54,60 54,62Q50,69 46,62Z",
        Color(0xFF38283B) to "M43,65Q46,68 50,64Q54,68 57,65Q56,72 50,68Q44,72 43,65Z",
        Color(0xFFFFFFFF) to "M48,8q1,5 5,6q-4,1 -5,6q-1,-5 -5,-6q4,-1 5,-6Z",
    ),
)
