USING System.Windows.Forms.Application.
USING System.Windows.Forms.Timer.

BLOCK-LEVEL ON ERROR UNDO, THROW.

CLASS EventLoopTest:

  DEFINE PRIVATE VARIABLE oTimer AS Timer   NO-UNDO.
  DEFINE PRIVATE VARIABLE iTicks AS INTEGER NO-UNDO.

  @Test.
  METHOD PUBLIC VOID waitForTimer():
    oTimer = NEW Timer().
    oTimer:Interval = 100.
    oTimer:Tick:Subscribe(onTick).
    oTimer:Start().
    WAIT-FOR Application:Run().
    OpenEdge.Core.Assert:Equals(1, iTicks).
  END METHOD.

  METHOD PRIVATE VOID onTick(sender AS System.Object, args AS System.EventArgs):
    oTimer:Stop().
    iTicks = iTicks + 1.
    Application:ExitThread().
  END METHOD.

END CLASS.
