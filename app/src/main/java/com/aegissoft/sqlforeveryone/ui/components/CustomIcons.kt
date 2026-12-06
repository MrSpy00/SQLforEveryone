package com.aegissoft.sqlforeveryone.ui.components

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathFillType
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.graphics.vector.path
import androidx.compose.ui.unit.dp

/**
 * Cohesive geometric minimal vector icon family for SQLforEveryone (zero emojis).
 * Uniform 1.75f stroke weight and precision rounded caps eliminate generic stock icon clutter.
 */
object CustomBrandIcons {

    /**
     * Precision geometric shield + stylized mark for aegisSoft.
     */
    val aegisSoftShield: ImageVector by lazy {
        ImageVector.Builder(
            name = "aegisSoftShield",
            defaultWidth = 24.dp,
            defaultHeight = 24.dp,
            viewportWidth = 24f,
            viewportHeight = 24f
        ).apply {
            path(
                stroke = SolidColor(Color.Black),
                strokeLineWidth = 1.75f,
                strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round
            ) {
                moveTo(12f, 2.5f)
                lineTo(19.5f, 5.4f)
                verticalLineTo(11.6f)
                curveTo(19.5f, 16.4f, 16.3f, 20.3f, 12f, 21.7f)
                curveTo(7.7f, 20.3f, 4.5f, 16.4f, 4.5f, 11.6f)
                verticalLineTo(5.4f)
                close()
            }
            path(
                stroke = SolidColor(Color.Black),
                strokeLineWidth = 1.75f,
                strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round
            ) {
                moveTo(9.2f, 14.8f)
                lineTo(12f, 8.4f)
                lineTo(14.8f, 14.8f)
                moveTo(10.1f, 12.8f)
                horizontalLineTo(13.9f)
            }
        }.build()
    }

    /**
     * Crisp GitHub Octocat silhouette for the MrSpy00 developer card.
     */
    val GitHubMark: ImageVector by lazy {
        ImageVector.Builder(
            name = "GitHubMark",
            defaultWidth = 24.dp,
            defaultHeight = 24.dp,
            viewportWidth = 24f,
            viewportHeight = 24f
        ).apply {
            path(
                fill = SolidColor(Color.Black),
                pathFillType = PathFillType.EvenOdd
            ) {
                moveTo(12f, 2f)
                curveTo(6.475f, 2f, 2f, 6.475f, 2f, 12f)
                curveTo(2f, 16.425f, 4.862f, 20.162f, 8.838f, 21.488f)
                curveTo(9.338f, 21.575f, 9.525f, 21.275f, 9.525f, 21.012f)
                curveTo(9.525f, 20.775f, 9.512f, 19.988f, 9.512f, 19.15f)
                curveTo(7f, 19.612f, 6.35f, 18.538f, 6.15f, 17.975f)
                curveTo(6.038f, 17.688f, 5.55f, 16.8f, 5.125f, 16.562f)
                curveTo(4.775f, 16.375f, 4.275f, 15.912f, 5.112f, 15.9f)
                curveTo(5.9f, 15.888f, 6.462f, 16.625f, 6.65f, 16.925f)
                curveTo(7.55f, 18.438f, 8.988f, 18.012f, 9.562f, 17.75f)
                curveTo(9.65f, 17.1f, 9.912f, 16.662f, 10.2f, 16.412f)
                curveTo(7.975f, 16.162f, 5.65f, 15.3f, 5.65f, 11.475f)
                curveTo(5.65f, 10.388f, 6.038f, 9.488f, 6.675f, 8.788f)
                curveTo(6.575f, 8.538f, 6.225f, 7.512f, 6.775f, 6.138f)
                curveTo(6.775f, 6.138f, 7.612f, 5.875f, 9.525f, 7.162f)
                curveTo(10.325f, 6.938f, 11.175f, 6.825f, 12.025f, 6.825f)
                curveTo(12.875f, 6.825f, 13.725f, 6.938f, 14.525f, 7.162f)
                curveTo(16.438f, 5.862f, 17.275f, 6.138f, 17.275f, 6.138f)
                curveTo(17.825f, 7.512f, 17.475f, 8.538f, 17.375f, 8.788f)
                curveTo(18.012f, 9.488f, 18.4f, 10.375f, 18.4f, 11.475f)
                curveTo(18.4f, 15.312f, 16.062f, 16.162f, 13.838f, 16.412f)
                curveTo(14.2f, 16.725f, 14.512f, 17.325f, 14.512f, 18.262f)
                curveTo(14.512f, 19.6f, 14.5f, 20.675f, 14.5f, 21.012f)
                curveTo(14.5f, 21.275f, 14.688f, 21.588f, 15.188f, 21.488f)
                curveTo(19.138f, 20.162f, 22f, 16.412f, 22f, 12f)
                curveTo(22f, 6.475f, 17.525f, 2f, 12f, 2f)
                close()
            }
        }.build()
    }

    /**
     * Layered SQL database cylinder vector mark.
     */
    val DatabaseLayers: ImageVector by lazy {
        ImageVector.Builder(
            name = "DatabaseLayers",
            defaultWidth = 24.dp,
            defaultHeight = 24.dp,
            viewportWidth = 24f,
            viewportHeight = 24f
        ).apply {
            path(
                stroke = SolidColor(Color.Black),
                strokeLineWidth = 1.75f,
                strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round
            ) {
                moveTo(4.5f, 6.5f)
                curveTo(4.5f, 4.7f, 7.86f, 3.25f, 12f, 3.25f)
                curveTo(16.14f, 3.25f, 19.5f, 4.7f, 19.5f, 6.5f)
                curveTo(19.5f, 8.3f, 16.14f, 9.75f, 12f, 9.75f)
                curveTo(7.86f, 9.75f, 4.5f, 8.3f, 4.5f, 6.5f)
                close()
            }
            path(
                stroke = SolidColor(Color.Black),
                strokeLineWidth = 1.75f,
                strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round
            ) {
                moveTo(4.5f, 6.5f)
                verticalLineTo(17.5f)
                curveTo(4.5f, 19.3f, 7.86f, 20.75f, 12f, 20.75f)
                curveTo(16.14f, 20.75f, 19.5f, 19.3f, 19.5f, 17.5f)
                verticalLineTo(6.5f)
            }
            path(
                stroke = SolidColor(Color.Black),
                strokeLineWidth = 1.75f,
                strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round
            ) {
                moveTo(4.5f, 12f)
                curveTo(4.5f, 13.8f, 7.86f, 15.25f, 12f, 15.25f)
                curveTo(16.14f, 15.25f, 19.5f, 13.8f, 19.5f, 12f)
            }
        }.build()
    }

    /**
     * Floating dock icon: Akademi (minimal dual-page technical manual).
     */
    val DockAcademy: ImageVector by lazy {
        ImageVector.Builder(
            name = "DockAcademy",
            defaultWidth = 24.dp,
            defaultHeight = 24.dp,
            viewportWidth = 24f,
            viewportHeight = 24f
        ).apply {
            path(
                stroke = SolidColor(Color.Black),
                strokeLineWidth = 1.75f,
                strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round
            ) {
                moveTo(3.5f, 6.2f)
                curveTo(3.5f, 5.2f, 4.3f, 4.5f, 5.3f, 4.5f)
                horizontalLineTo(9.2f)
                curveTo(10.8f, 4.5f, 12f, 5.7f, 12f, 7.3f)
                verticalLineTo(19.5f)
                curveTo(12f, 18.2f, 10.9f, 17.3f, 9.5f, 17.3f)
                horizontalLineTo(4.8f)
                curveTo(4.1f, 17.3f, 3.5f, 16.7f, 3.5f, 16f)
                close()
            }
            path(
                stroke = SolidColor(Color.Black),
                strokeLineWidth = 1.75f,
                strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round
            ) {
                moveTo(20.5f, 6.2f)
                curveTo(20.5f, 5.2f, 19.7f, 4.5f, 18.7f, 4.5f)
                horizontalLineTo(14.8f)
                curveTo(13.2f, 4.5f, 12f, 5.7f, 12f, 7.3f)
                verticalLineTo(19.5f)
                curveTo(12f, 18.2f, 13.1f, 17.3f, 14.5f, 17.3f)
                horizontalLineTo(19.2f)
                curveTo(19.9f, 17.3f, 20.5f, 16.7f, 20.5f, 16f)
                close()
            }
        }.build()
    }

    /**
     * Floating dock icon: Üreteç (precision schema grid + node creator).
     */
    val DockGenerator: ImageVector by lazy {
        ImageVector.Builder(
            name = "DockGenerator",
            defaultWidth = 24.dp,
            defaultHeight = 24.dp,
            viewportWidth = 24f,
            viewportHeight = 24f
        ).apply {
            path(
                stroke = SolidColor(Color.Black),
                strokeLineWidth = 1.75f,
                strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round
            ) {
                moveTo(4f, 6.5f)
                curveTo(4f, 5.12f, 5.12f, 4f, 6.5f, 4f)
                horizontalLineTo(17.5f)
                curveTo(18.88f, 4f, 20f, 5.12f, 20f, 6.5f)
                verticalLineTo(12.5f)
                moveTo(4f, 6.5f)
                verticalLineTo(17.5f)
                curveTo(4f, 18.88f, 5.12f, 20f, 6.5f, 20f)
                horizontalLineTo(12.5f)
                moveTo(4f, 9.5f)
                horizontalLineTo(20f)
                moveTo(10f, 9.5f)
                verticalLineTo(20f)
            }
            path(
                stroke = SolidColor(Color.Black),
                strokeLineWidth = 1.75f,
                strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round
            ) {
                moveTo(17.5f, 14.5f)
                verticalLineTo(20.5f)
                moveTo(14.5f, 17.5f)
                horizontalLineTo(20.5f)
            }
        }.build()
    }

    /**
     * Floating dock icon: SQL Stüdyo (crisp rounded code terminal frame with >_).
     */
    val DockTerminal: ImageVector by lazy {
        ImageVector.Builder(
            name = "DockTerminal",
            defaultWidth = 24.dp,
            defaultHeight = 24.dp,
            viewportWidth = 24f,
            viewportHeight = 24f
        ).apply {
            path(
                stroke = SolidColor(Color.Black),
                strokeLineWidth = 1.75f,
                strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round
            ) {
                moveTo(5.5f, 4.5f)
                horizontalLineTo(18.5f)
                curveTo(19.88f, 4.5f, 21f, 5.62f, 21f, 7f)
                verticalLineTo(17f)
                curveTo(21f, 18.38f, 19.88f, 19.5f, 18.5f, 19.5f)
                horizontalLineTo(5.5f)
                curveTo(4.12f, 19.5f, 3f, 18.38f, 3f, 17f)
                verticalLineTo(7f)
                curveTo(3f, 5.62f, 4.12f, 4.5f, 5.5f, 4.5f)
                close()
            }
            path(
                stroke = SolidColor(Color.Black),
                strokeLineWidth = 1.85f,
                strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round
            ) {
                moveTo(7.5f, 9.5f)
                lineTo(10.5f, 12f)
                lineTo(7.5f, 14.5f)
                moveTo(12.5f, 14.5f)
                horizontalLineTo(16.5f)
            }
        }.build()
    }

    /**
     * Floating dock icon: Test & Görevler (precision verified badge hexagon).
     */
    val DockPractice: ImageVector by lazy {
        ImageVector.Builder(
            name = "DockPractice",
            defaultWidth = 24.dp,
            defaultHeight = 24.dp,
            viewportWidth = 24f,
            viewportHeight = 24f
        ).apply {
            path(
                stroke = SolidColor(Color.Black),
                strokeLineWidth = 1.75f,
                strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round
            ) {
                moveTo(12f, 3f)
                lineTo(19.5f, 7.25f)
                verticalLineTo(16.75f)
                lineTo(12f, 21f)
                lineTo(4.5f, 16.75f)
                verticalLineTo(7.25f)
                close()
            }
            path(
                stroke = SolidColor(Color.Black),
                strokeLineWidth = 1.85f,
                strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round
            ) {
                moveTo(8.8f, 12.2f)
                lineTo(11f, 14.4f)
                lineTo(15.4f, 9.8f)
            }
        }.build()
    }

    /**
     * Floating dock icon: Ayarlar (precision 3-track studio faders).
     */
    val DockSettings: ImageVector by lazy {
        ImageVector.Builder(
            name = "DockSettings",
            defaultWidth = 24.dp,
            defaultHeight = 24.dp,
            viewportWidth = 24f,
            viewportHeight = 24f
        ).apply {
            path(
                stroke = SolidColor(Color.Black),
                strokeLineWidth = 1.75f,
                strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round
            ) {
                moveTo(4f, 7f)
                horizontalLineTo(9f)
                moveTo(13f, 7f)
                horizontalLineTo(20f)
                moveTo(4f, 12f)
                horizontalLineTo(14f)
                moveTo(18f, 12f)
                horizontalLineTo(20f)
                moveTo(4f, 17f)
                horizontalLineTo(7f)
                moveTo(11f, 17f)
                horizontalLineTo(20f)
            }
            path(
                stroke = SolidColor(Color.Black),
                strokeLineWidth = 1.75f,
                strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round
            ) {
                moveTo(11f, 5.2f)
                verticalLineTo(8.8f)
                moveTo(16f, 10.2f)
                verticalLineTo(13.8f)
                moveTo(9f, 15.2f)
                verticalLineTo(18.8f)
            }
        }.build()
    }
}
