$ErrorActionPreference = 'Stop'
$guideRoot = Split-Path $PSScriptRoot -Parent
$word = New-Object -ComObject Word.Application
$word.Visible = $false
$word.DisplayAlerts = 0
try {
    $document = $word.Documents.Open((Join-Path $guideRoot 'Paybus_User_Guide.docx'))
    $document.Fields.Update() | Out-Null
    foreach ($toc in $document.TablesOfContents) {
        $toc.Update()
        $toc.Range.Font.Size = 9
        $toc.Range.ParagraphFormat.SpaceBefore = 0
        $toc.Range.ParagraphFormat.SpaceAfter = 0
        $toc.Range.ParagraphFormat.LineSpacingRule = 4
        $toc.Range.ParagraphFormat.LineSpacing = 11
    }
    $document.Repaginate()
    foreach ($toc in $document.TablesOfContents) { $toc.UpdatePageNumbers() }
    $document.Save()
    $document.ExportAsFixedFormat((Join-Path $guideRoot 'Paybus_User_Guide.pdf'), 17)
    Write-Output ('Exported pages: ' + $document.ComputeStatistics(2))
    $document.Close(0)
} finally {
    $word.Quit()
    [System.Runtime.InteropServices.Marshal]::ReleaseComObject($word) | Out-Null
}
