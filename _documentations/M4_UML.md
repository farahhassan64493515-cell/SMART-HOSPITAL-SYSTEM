# Member 4 UML diagrams

These diagrams reflect the implemented pharmacy and billing path and can be copied into the project report or rendered by a Mermaid-compatible editor.

## Sequence: dispense medication

```drawio
<mxfile>
  <diagram id="pGLcq9F5bDa0AuEV5wKI" name="Page-1">
    <mxGraphModel dx="1493" dy="1564" grid="1" gridSize="10" guides="1" tooltips="0" connect="1" arrows="1" fold="1" page="1" pageScale="1" pageWidth="850" pageHeight="1100" background="light-dark(#FFFFFF,#000000)" math="0" shadow="0">
      <root>
        <mxCell id="OFNBV_naRgIBBBlC_lx6-0" />
        <mxCell id="OFNBV_naRgIBBBlC_lx6-1" parent="OFNBV_naRgIBBBlC_lx6-0" />
        <UserObject label="" mermaidData="{&#xa;  &quot;data&quot;: &quot;sequenceDiagram\r\n    actor Pharmacist\r\n    participant UI as PharmacyBillingPanel\r\n    participant Proxy as ProxyPharmacyService\r\n    participant Pharmacy as PharmacyService\r\n    participant Inventory as Medication Repository\r\n    participant Dispenses as Dispense Repository\r\n    participant Billing as BillingService\r\n    participant Invoices as Invoice Repository\r\n\r\n    Pharmacist-&gt;&gt;UI: Select prescription and requested quantity\r\n    UI-&gt;&gt;Proxy: dispensePrescription(rxId, quantity)\r\n    Proxy-&gt;&gt;Proxy: require ADMIN or PHARMACIST\r\n    Proxy-&gt;&gt;Pharmacy: dispensePrescription(rxId, quantity)\r\n    Pharmacy-&gt;&gt;Pharmacy: lock prescription then medication\r\n    Pharmacy-&gt;&gt;Inventory: Load medication and check stock\r\n    Pharmacy-&gt;&gt;Inventory: Save reduced stock\r\n    Pharmacy-&gt;&gt;Dispenses: Save fulfillment record\r\n    Pharmacy-&gt;&gt;Billing: updateMedicationCharge(record, medication)\r\n    Billing-&gt;&gt;Invoices: Replace medication charge line\r\n    Billing--&gt;&gt;UI: Updated dispense status\r\n    UI--&gt;&gt;Pharmacist: Refresh stock and pending list&quot;,&#xa;  &quot;config&quot;: null&#xa;}" id="mWMaIOMfKcrKjhwAHgYP-0">
          <mxCell connectable="0" parent="OFNBV_naRgIBBBlC_lx6-1" style="group;transparentBounds=1;editIcon=1;lockedGroup=0;groupPadding=10;" vertex="1">
            <mxGeometry as="geometry" />
          </mxCell>
        </UserObject>
        <UserObject label="Pharmacist" mermaidId="n:Pharmacist" mermaidBaseStyle="html=1;shape=umlLifeline;perimeter=lifelinePerimeter;whiteSpace=wrap;container=1;dropTarget=0;collapsible=0;recursiveResize=0;outlineConnect=0;portConstraint=eastwest;newEdgeStyle={&quot;edgeStyle&quot;:&quot;sequenceEdgeStyle&quot;,&quot;libavoidRouting&quot;:0,&quot;curved&quot;:0,&quot;rounded&quot;:0};lifelineDashed=0;strokeWidth=2;rounded=1;absoluteArcSize=1;arcSize=6;lifelineColor=light-dark(#9370DB,#cccccc);participant=seqActorStick;verticalAlign=bottom;align=center;spacingBottom=4;size=90;lifelineMirror=1;fillColor=light-dark(#ECECFF,#1f2020);strokeColor=light-dark(#9370DB,#cccccc);fontColor=light-dark(#333333,#cccccc);fontFamily=Trebuchet MS,Verdana,Arial,sans-serif;fontSize=16;" mermaidBaseValue="Pharmacist" id="OFNBV_naRgIBBBlC_lx6-2">
          <mxCell parent="mWMaIOMfKcrKjhwAHgYP-0" style="html=1;shape=umlLifeline;perimeter=lifelinePerimeter;whiteSpace=wrap;container=1;dropTarget=0;collapsible=0;recursiveResize=0;outlineConnect=0;portConstraint=eastwest;newEdgeStyle={&quot;edgeStyle&quot;:&quot;sequenceEdgeStyle&quot;,&quot;libavoidRouting&quot;:0,&quot;curved&quot;:0,&quot;rounded&quot;:0};lifelineDashed=0;strokeWidth=2;rounded=1;absoluteArcSize=1;arcSize=6;lifelineColor=light-dark(#9370DB,#cccccc);participant=seqActorStick;verticalAlign=bottom;align=center;spacingBottom=4;size=90;lifelineMirror=1;fillColor=light-dark(#ECECFF,#1f2020);strokeColor=light-dark(#9370DB,#cccccc);fontColor=light-dark(#333333,#cccccc);fontFamily=Trebuchet MS,Verdana,Arial,sans-serif;fontSize=16;" vertex="1">
            <mxGeometry height="787" width="150" x="10" y="10" as="geometry" />
          </mxCell>
        </UserObject>
        <UserObject label="PharmacyBillingPanel" mermaidId="n:UI" mermaidBaseStyle="html=1;shape=umlLifeline;perimeter=lifelinePerimeter;whiteSpace=wrap;container=1;dropTarget=0;collapsible=0;recursiveResize=0;outlineConnect=0;portConstraint=eastwest;newEdgeStyle={&quot;edgeStyle&quot;:&quot;sequenceEdgeStyle&quot;,&quot;libavoidRouting&quot;:0,&quot;curved&quot;:0,&quot;rounded&quot;:0};lifelineDashed=0;strokeWidth=2;rounded=1;absoluteArcSize=1;arcSize=6;lifelineColor=light-dark(#9370DB,#cccccc);size=65;lifelineMirror=1;fillColor=light-dark(#ECECFF,#1f2020);strokeColor=light-dark(#9370DB,#cccccc);fontColor=light-dark(#333333,#cccccc);fontFamily=Trebuchet MS,Verdana,Arial,sans-serif;fontSize=16;" mermaidBaseValue="PharmacyBillingPanel" id="OFNBV_naRgIBBBlC_lx6-3">
          <mxCell parent="mWMaIOMfKcrKjhwAHgYP-0" style="html=1;shape=umlLifeline;perimeter=lifelinePerimeter;whiteSpace=wrap;container=1;dropTarget=0;collapsible=0;recursiveResize=0;outlineConnect=0;portConstraint=eastwest;newEdgeStyle={&quot;edgeStyle&quot;:&quot;sequenceEdgeStyle&quot;,&quot;libavoidRouting&quot;:0,&quot;curved&quot;:0,&quot;rounded&quot;:0};lifelineDashed=0;strokeWidth=2;rounded=1;absoluteArcSize=1;arcSize=6;lifelineColor=light-dark(#9370DB,#cccccc);size=65;lifelineMirror=1;fillColor=light-dark(#ECECFF,#1f2020);strokeColor=light-dark(#9370DB,#cccccc);fontColor=light-dark(#333333,#cccccc);fontFamily=Trebuchet MS,Verdana,Arial,sans-serif;fontSize=16;" vertex="1">
            <mxGeometry height="762" width="156" x="364" y="10" as="geometry" />
          </mxCell>
        </UserObject>
        <UserObject label="ProxyPharmacyService" mermaidId="n:Proxy" mermaidBaseStyle="html=1;shape=umlLifeline;perimeter=lifelinePerimeter;whiteSpace=wrap;container=1;dropTarget=0;collapsible=0;recursiveResize=0;outlineConnect=0;portConstraint=eastwest;newEdgeStyle={&quot;edgeStyle&quot;:&quot;sequenceEdgeStyle&quot;,&quot;libavoidRouting&quot;:0,&quot;curved&quot;:0,&quot;rounded&quot;:0};lifelineDashed=0;strokeWidth=2;rounded=1;absoluteArcSize=1;arcSize=6;lifelineColor=light-dark(#9370DB,#cccccc);size=65;lifelineMirror=1;fillColor=light-dark(#ECECFF,#1f2020);strokeColor=light-dark(#9370DB,#cccccc);fontColor=light-dark(#333333,#cccccc);fontFamily=Trebuchet MS,Verdana,Arial,sans-serif;fontSize=16;" mermaidBaseValue="ProxyPharmacyService" id="OFNBV_naRgIBBBlC_lx6-4">
          <mxCell parent="mWMaIOMfKcrKjhwAHgYP-0" style="html=1;shape=umlLifeline;perimeter=lifelinePerimeter;whiteSpace=wrap;container=1;dropTarget=0;collapsible=0;recursiveResize=0;outlineConnect=0;portConstraint=eastwest;newEdgeStyle={&quot;edgeStyle&quot;:&quot;sequenceEdgeStyle&quot;,&quot;libavoidRouting&quot;:0,&quot;curved&quot;:0,&quot;rounded&quot;:0};lifelineDashed=0;strokeWidth=2;rounded=1;absoluteArcSize=1;arcSize=6;lifelineColor=light-dark(#9370DB,#cccccc);size=65;lifelineMirror=1;fillColor=light-dark(#ECECFF,#1f2020);strokeColor=light-dark(#9370DB,#cccccc);fontColor=light-dark(#333333,#cccccc);fontFamily=Trebuchet MS,Verdana,Arial,sans-serif;fontSize=16;" vertex="1">
            <mxGeometry height="762" width="164" x="667" y="10" as="geometry" />
          </mxCell>
        </UserObject>
        <UserObject label="PharmacyService" mermaidId="n:Pharmacy" mermaidBaseStyle="html=1;shape=umlLifeline;perimeter=lifelinePerimeter;whiteSpace=wrap;container=1;dropTarget=0;collapsible=0;recursiveResize=0;outlineConnect=0;portConstraint=eastwest;newEdgeStyle={&quot;edgeStyle&quot;:&quot;sequenceEdgeStyle&quot;,&quot;libavoidRouting&quot;:0,&quot;curved&quot;:0,&quot;rounded&quot;:0};lifelineDashed=0;strokeWidth=2;rounded=1;absoluteArcSize=1;arcSize=6;lifelineColor=light-dark(#9370DB,#cccccc);size=65;lifelineMirror=1;fillColor=light-dark(#ECECFF,#1f2020);strokeColor=light-dark(#9370DB,#cccccc);fontColor=light-dark(#333333,#cccccc);fontFamily=Trebuchet MS,Verdana,Arial,sans-serif;fontSize=16;" mermaidBaseValue="PharmacyService" id="OFNBV_naRgIBBBlC_lx6-5">
          <mxCell parent="mWMaIOMfKcrKjhwAHgYP-0" style="html=1;shape=umlLifeline;perimeter=lifelinePerimeter;whiteSpace=wrap;container=1;dropTarget=0;collapsible=0;recursiveResize=0;outlineConnect=0;portConstraint=eastwest;newEdgeStyle={&quot;edgeStyle&quot;:&quot;sequenceEdgeStyle&quot;,&quot;libavoidRouting&quot;:0,&quot;curved&quot;:0,&quot;rounded&quot;:0};lifelineDashed=0;strokeWidth=2;rounded=1;absoluteArcSize=1;arcSize=6;lifelineColor=light-dark(#9370DB,#cccccc);size=65;lifelineMirror=1;fillColor=light-dark(#ECECFF,#1f2020);strokeColor=light-dark(#9370DB,#cccccc);fontColor=light-dark(#333333,#cccccc);fontFamily=Trebuchet MS,Verdana,Arial,sans-serif;fontSize=16;" vertex="1">
            <mxGeometry height="762" width="150" x="981" y="10" as="geometry" />
          </mxCell>
        </UserObject>
        <UserObject label="Medication Repository" mermaidId="n:Inventory" mermaidBaseStyle="html=1;shape=umlLifeline;perimeter=lifelinePerimeter;whiteSpace=wrap;container=1;dropTarget=0;collapsible=0;recursiveResize=0;outlineConnect=0;portConstraint=eastwest;newEdgeStyle={&quot;edgeStyle&quot;:&quot;sequenceEdgeStyle&quot;,&quot;libavoidRouting&quot;:0,&quot;curved&quot;:0,&quot;rounded&quot;:0};lifelineDashed=0;strokeWidth=2;rounded=1;absoluteArcSize=1;arcSize=6;lifelineColor=light-dark(#9370DB,#cccccc);size=65;lifelineMirror=1;fillColor=light-dark(#ECECFF,#1f2020);strokeColor=light-dark(#9370DB,#cccccc);fontColor=light-dark(#333333,#cccccc);fontFamily=Trebuchet MS,Verdana,Arial,sans-serif;fontSize=16;" mermaidBaseValue="Medication Repository" id="OFNBV_naRgIBBBlC_lx6-6">
          <mxCell parent="mWMaIOMfKcrKjhwAHgYP-0" style="html=1;shape=umlLifeline;perimeter=lifelinePerimeter;whiteSpace=wrap;container=1;dropTarget=0;collapsible=0;recursiveResize=0;outlineConnect=0;portConstraint=eastwest;newEdgeStyle={&quot;edgeStyle&quot;:&quot;sequenceEdgeStyle&quot;,&quot;libavoidRouting&quot;:0,&quot;curved&quot;:0,&quot;rounded&quot;:0};lifelineDashed=0;strokeWidth=2;rounded=1;absoluteArcSize=1;arcSize=6;lifelineColor=light-dark(#9370DB,#cccccc);size=65;lifelineMirror=1;fillColor=light-dark(#ECECFF,#1f2020);strokeColor=light-dark(#9370DB,#cccccc);fontColor=light-dark(#333333,#cccccc);fontFamily=Trebuchet MS,Verdana,Arial,sans-serif;fontSize=16;" vertex="1">
            <mxGeometry height="762" width="162" x="1263" y="10" as="geometry" />
          </mxCell>
        </UserObject>
        <UserObject label="Dispense Repository" mermaidId="n:Dispenses" mermaidBaseStyle="html=1;shape=umlLifeline;perimeter=lifelinePerimeter;whiteSpace=wrap;container=1;dropTarget=0;collapsible=0;recursiveResize=0;outlineConnect=0;portConstraint=eastwest;newEdgeStyle={&quot;edgeStyle&quot;:&quot;sequenceEdgeStyle&quot;,&quot;libavoidRouting&quot;:0,&quot;curved&quot;:0,&quot;rounded&quot;:0};lifelineDashed=0;strokeWidth=2;rounded=1;absoluteArcSize=1;arcSize=6;lifelineColor=light-dark(#9370DB,#cccccc);size=65;lifelineMirror=1;fillColor=light-dark(#ECECFF,#1f2020);strokeColor=light-dark(#9370DB,#cccccc);fontColor=light-dark(#333333,#cccccc);fontFamily=Trebuchet MS,Verdana,Arial,sans-serif;fontSize=16;" mermaidBaseValue="Dispense Repository" id="OFNBV_naRgIBBBlC_lx6-7">
          <mxCell parent="mWMaIOMfKcrKjhwAHgYP-0" style="html=1;shape=umlLifeline;perimeter=lifelinePerimeter;whiteSpace=wrap;container=1;dropTarget=0;collapsible=0;recursiveResize=0;outlineConnect=0;portConstraint=eastwest;newEdgeStyle={&quot;edgeStyle&quot;:&quot;sequenceEdgeStyle&quot;,&quot;libavoidRouting&quot;:0,&quot;curved&quot;:0,&quot;rounded&quot;:0};lifelineDashed=0;strokeWidth=2;rounded=1;absoluteArcSize=1;arcSize=6;lifelineColor=light-dark(#9370DB,#cccccc);size=65;lifelineMirror=1;fillColor=light-dark(#ECECFF,#1f2020);strokeColor=light-dark(#9370DB,#cccccc);fontColor=light-dark(#333333,#cccccc);fontFamily=Trebuchet MS,Verdana,Arial,sans-serif;fontSize=16;" vertex="1">
            <mxGeometry height="762" width="150" x="1475" y="10" as="geometry" />
          </mxCell>
        </UserObject>
        <UserObject label="BillingService" mermaidId="n:Billing" mermaidBaseStyle="html=1;shape=umlLifeline;perimeter=lifelinePerimeter;whiteSpace=wrap;container=1;dropTarget=0;collapsible=0;recursiveResize=0;outlineConnect=0;portConstraint=eastwest;newEdgeStyle={&quot;edgeStyle&quot;:&quot;sequenceEdgeStyle&quot;,&quot;libavoidRouting&quot;:0,&quot;curved&quot;:0,&quot;rounded&quot;:0};lifelineDashed=0;strokeWidth=2;rounded=1;absoluteArcSize=1;arcSize=6;lifelineColor=light-dark(#9370DB,#cccccc);size=65;lifelineMirror=1;fillColor=light-dark(#ECECFF,#1f2020);strokeColor=light-dark(#9370DB,#cccccc);fontColor=light-dark(#333333,#cccccc);fontFamily=Trebuchet MS,Verdana,Arial,sans-serif;fontSize=16;" mermaidBaseValue="BillingService" id="OFNBV_naRgIBBBlC_lx6-8">
          <mxCell parent="mWMaIOMfKcrKjhwAHgYP-0" style="html=1;shape=umlLifeline;perimeter=lifelinePerimeter;whiteSpace=wrap;container=1;dropTarget=0;collapsible=0;recursiveResize=0;outlineConnect=0;portConstraint=eastwest;newEdgeStyle={&quot;edgeStyle&quot;:&quot;sequenceEdgeStyle&quot;,&quot;libavoidRouting&quot;:0,&quot;curved&quot;:0,&quot;rounded&quot;:0};lifelineDashed=0;strokeWidth=2;rounded=1;absoluteArcSize=1;arcSize=6;lifelineColor=light-dark(#9370DB,#cccccc);size=65;lifelineMirror=1;fillColor=light-dark(#ECECFF,#1f2020);strokeColor=light-dark(#9370DB,#cccccc);fontColor=light-dark(#333333,#cccccc);fontFamily=Trebuchet MS,Verdana,Arial,sans-serif;fontSize=16;" vertex="1">
            <mxGeometry height="762" width="150" x="1675" y="10" as="geometry" />
          </mxCell>
        </UserObject>
        <UserObject label="Invoice Repository" mermaidId="n:Invoices" mermaidBaseStyle="html=1;shape=umlLifeline;perimeter=lifelinePerimeter;whiteSpace=wrap;container=1;dropTarget=0;collapsible=0;recursiveResize=0;outlineConnect=0;portConstraint=eastwest;newEdgeStyle={&quot;edgeStyle&quot;:&quot;sequenceEdgeStyle&quot;,&quot;libavoidRouting&quot;:0,&quot;curved&quot;:0,&quot;rounded&quot;:0};lifelineDashed=0;strokeWidth=2;rounded=1;absoluteArcSize=1;arcSize=6;lifelineColor=light-dark(#9370DB,#cccccc);size=65;lifelineMirror=1;fillColor=light-dark(#ECECFF,#1f2020);strokeColor=light-dark(#9370DB,#cccccc);fontColor=light-dark(#333333,#cccccc);fontFamily=Trebuchet MS,Verdana,Arial,sans-serif;fontSize=16;" mermaidBaseValue="Invoice Repository" id="OFNBV_naRgIBBBlC_lx6-9">
          <mxCell parent="mWMaIOMfKcrKjhwAHgYP-0" style="html=1;shape=umlLifeline;perimeter=lifelinePerimeter;whiteSpace=wrap;container=1;dropTarget=0;collapsible=0;recursiveResize=0;outlineConnect=0;portConstraint=eastwest;newEdgeStyle={&quot;edgeStyle&quot;:&quot;sequenceEdgeStyle&quot;,&quot;libavoidRouting&quot;:0,&quot;curved&quot;:0,&quot;rounded&quot;:0};lifelineDashed=0;strokeWidth=2;rounded=1;absoluteArcSize=1;arcSize=6;lifelineColor=light-dark(#9370DB,#cccccc);size=65;lifelineMirror=1;fillColor=light-dark(#ECECFF,#1f2020);strokeColor=light-dark(#9370DB,#cccccc);fontColor=light-dark(#333333,#cccccc);fontFamily=Trebuchet MS,Verdana,Arial,sans-serif;fontSize=16;" vertex="1">
            <mxGeometry height="762" width="150" x="1950" y="10" as="geometry" />
          </mxCell>
        </UserObject>
        <UserObject label="Select prescription and requested quantity" mermaidId="e:Pharmacist-&gt;UI#0" mermaidBaseStyle="endArrow=block;endSize=9;verticalAlign=bottom;spacingBottom=2;edgeStyle=sequenceEdgeStyle;libavoidRouting=0;curved=0;rounded=0;fontSize=16;labelBackgroundColor=none;strokeWidth=1.5;strokeColor=light-dark(#333333,#cccccc);fontColor=light-dark(#333333,#cccccc);fontFamily=Trebuchet MS,Verdana,Arial,sans-serif;" mermaidBaseValue="Select prescription and requested quantity" id="OFNBV_naRgIBBBlC_lx6-10">
          <mxCell edge="1" parent="mWMaIOMfKcrKjhwAHgYP-0" source="OFNBV_naRgIBBBlC_lx6-2" style="endArrow=block;endSize=9;verticalAlign=bottom;spacingBottom=2;edgeStyle=sequenceEdgeStyle;libavoidRouting=0;curved=0;rounded=0;fontSize=16;labelBackgroundColor=none;strokeWidth=1.5;strokeColor=light-dark(#333333,#cccccc);fontColor=light-dark(#333333,#cccccc);fontFamily=Trebuchet MS,Verdana,Arial,sans-serif;" target="OFNBV_naRgIBBBlC_lx6-3">
            <mxGeometry relative="1" as="geometry">
              <Array as="points">
                <mxPoint x="264" y="121" />
              </Array>
              <mxPoint x="85" y="121" as="sourcePoint" />
              <mxPoint x="442" y="121" as="targetPoint" />
            </mxGeometry>
          </mxCell>
        </UserObject>
        <UserObject label="dispensePrescription(rxId, quantity)" mermaidId="e:UI-&gt;Proxy#0" mermaidBaseStyle="endArrow=block;endSize=9;verticalAlign=bottom;spacingBottom=2;edgeStyle=sequenceEdgeStyle;libavoidRouting=0;curved=0;rounded=0;fontSize=16;labelBackgroundColor=none;strokeWidth=1.5;strokeColor=light-dark(#333333,#cccccc);fontColor=light-dark(#333333,#cccccc);fontFamily=Trebuchet MS,Verdana,Arial,sans-serif;" mermaidBaseValue="dispensePrescription(rxId, quantity)" id="OFNBV_naRgIBBBlC_lx6-11">
          <mxCell edge="1" parent="mWMaIOMfKcrKjhwAHgYP-0" source="OFNBV_naRgIBBBlC_lx6-3" style="endArrow=block;endSize=9;verticalAlign=bottom;spacingBottom=2;edgeStyle=sequenceEdgeStyle;libavoidRouting=0;curved=0;rounded=0;fontSize=16;labelBackgroundColor=none;strokeWidth=1.5;strokeColor=light-dark(#333333,#cccccc);fontColor=light-dark(#333333,#cccccc);fontFamily=Trebuchet MS,Verdana,Arial,sans-serif;" target="OFNBV_naRgIBBBlC_lx6-4">
            <mxGeometry relative="1" as="geometry">
              <Array as="points">
                <mxPoint x="596" y="167" />
              </Array>
              <mxPoint x="442" y="167" as="sourcePoint" />
              <mxPoint x="749" y="167" as="targetPoint" />
            </mxGeometry>
          </mxCell>
        </UserObject>
        <UserObject label="" mermaidId="e:Proxy-&gt;Proxy#0" mermaidBaseStyle="edgeStyle=sequenceEdgeStyle;libavoidRouting=0;curved=1;endArrow=block;endSize=9;verticalAlign=bottom;align=center;fontSize=16;labelBackgroundColor=none;strokeWidth=1.5;strokeColor=light-dark(#333333,#cccccc);fontColor=light-dark(#333333,#cccccc);fontFamily=Trebuchet MS,Verdana,Arial,sans-serif;" mermaidBaseValue="" id="OFNBV_naRgIBBBlC_lx6-12">
          <mxCell edge="1" parent="mWMaIOMfKcrKjhwAHgYP-0" source="OFNBV_naRgIBBBlC_lx6-4" style="edgeStyle=sequenceEdgeStyle;libavoidRouting=0;curved=1;endArrow=block;endSize=9;verticalAlign=bottom;align=center;fontSize=16;labelBackgroundColor=none;strokeWidth=1.5;strokeColor=light-dark(#333333,#cccccc);fontColor=light-dark(#333333,#cccccc);fontFamily=Trebuchet MS,Verdana,Arial,sans-serif;" target="OFNBV_naRgIBBBlC_lx6-4">
            <mxGeometry relative="1" as="geometry">
              <Array as="points">
                <mxPoint x="784" y="213" />
                <mxPoint x="788" y="225" />
                <mxPoint x="784" y="237" />
              </Array>
              <mxPoint x="749" y="213" as="sourcePoint" />
              <mxPoint x="749" y="237" as="targetPoint" />
            </mxGeometry>
          </mxCell>
        </UserObject>
        <mxCell id="OFNBV_naRgIBBBlC_lx6-13" parent="mWMaIOMfKcrKjhwAHgYP-0" style="text;html=1;strokeColor=none;fillColor=none;align=center;verticalAlign=middle;fontFamily=Trebuchet MS,Verdana,Arial,sans-serif;fontSize=16;fontColor=light-dark(#333333,#cccccc);" value="require ADMIN or PHARMACIST" vertex="1">
          <mxGeometry height="18" width="200" x="649" y="187" as="geometry" />
        </mxCell>
        <UserObject label="dispensePrescription(rxId, quantity)" mermaidId="e:Proxy-&gt;Pharmacy#0" mermaidBaseStyle="endArrow=block;endSize=9;verticalAlign=bottom;spacingBottom=2;edgeStyle=sequenceEdgeStyle;libavoidRouting=0;curved=0;rounded=0;fontSize=16;labelBackgroundColor=none;strokeWidth=1.5;strokeColor=light-dark(#333333,#cccccc);fontColor=light-dark(#333333,#cccccc);fontFamily=Trebuchet MS,Verdana,Arial,sans-serif;" mermaidBaseValue="dispensePrescription(rxId, quantity)" id="OFNBV_naRgIBBBlC_lx6-14">
          <mxCell edge="1" parent="mWMaIOMfKcrKjhwAHgYP-0" source="OFNBV_naRgIBBBlC_lx6-4" style="endArrow=block;endSize=9;verticalAlign=bottom;spacingBottom=2;edgeStyle=sequenceEdgeStyle;libavoidRouting=0;curved=0;rounded=0;fontSize=16;labelBackgroundColor=none;strokeWidth=1.5;strokeColor=light-dark(#333333,#cccccc);fontColor=light-dark(#333333,#cccccc);fontFamily=Trebuchet MS,Verdana,Arial,sans-serif;" target="OFNBV_naRgIBBBlC_lx6-5">
            <mxGeometry relative="1" as="geometry">
              <Array as="points">
                <mxPoint x="903" y="289" />
              </Array>
              <mxPoint x="749" y="289" as="sourcePoint" />
              <mxPoint x="1056" y="289" as="targetPoint" />
            </mxGeometry>
          </mxCell>
        </UserObject>
        <UserObject label="" mermaidId="e:Pharmacy-&gt;Pharmacy#0" mermaidBaseStyle="edgeStyle=sequenceEdgeStyle;libavoidRouting=0;curved=1;endArrow=block;endSize=9;verticalAlign=bottom;align=center;fontSize=16;labelBackgroundColor=none;strokeWidth=1.5;strokeColor=light-dark(#333333,#cccccc);fontColor=light-dark(#333333,#cccccc);fontFamily=Trebuchet MS,Verdana,Arial,sans-serif;" mermaidBaseValue="" id="OFNBV_naRgIBBBlC_lx6-15">
          <mxCell edge="1" parent="mWMaIOMfKcrKjhwAHgYP-0" source="OFNBV_naRgIBBBlC_lx6-5" style="edgeStyle=sequenceEdgeStyle;libavoidRouting=0;curved=1;endArrow=block;endSize=9;verticalAlign=bottom;align=center;fontSize=16;labelBackgroundColor=none;strokeWidth=1.5;strokeColor=light-dark(#333333,#cccccc);fontColor=light-dark(#333333,#cccccc);fontFamily=Trebuchet MS,Verdana,Arial,sans-serif;" target="OFNBV_naRgIBBBlC_lx6-5">
            <mxGeometry relative="1" as="geometry">
              <Array as="points">
                <mxPoint x="1091" y="335" />
                <mxPoint x="1095" y="347" />
                <mxPoint x="1091" y="359" />
              </Array>
              <mxPoint x="1056" y="335" as="sourcePoint" />
              <mxPoint x="1056" y="359" as="targetPoint" />
            </mxGeometry>
          </mxCell>
        </UserObject>
        <mxCell id="OFNBV_naRgIBBBlC_lx6-16" parent="mWMaIOMfKcrKjhwAHgYP-0" style="text;html=1;strokeColor=none;fillColor=none;align=center;verticalAlign=middle;fontFamily=Trebuchet MS,Verdana,Arial,sans-serif;fontSize=16;fontColor=light-dark(#333333,#cccccc);" value="lock prescription then medication" vertex="1">
          <mxGeometry height="18" width="200" x="956" y="309" as="geometry" />
        </mxCell>
        <UserObject label="Load medication and check stock" mermaidId="e:Pharmacy-&gt;Inventory#0" mermaidBaseStyle="endArrow=block;endSize=9;verticalAlign=bottom;spacingBottom=2;edgeStyle=sequenceEdgeStyle;libavoidRouting=0;curved=0;rounded=0;fontSize=16;labelBackgroundColor=none;strokeWidth=1.5;strokeColor=light-dark(#333333,#cccccc);fontColor=light-dark(#333333,#cccccc);fontFamily=Trebuchet MS,Verdana,Arial,sans-serif;" mermaidBaseValue="Load medication and check stock" id="OFNBV_naRgIBBBlC_lx6-17">
          <mxCell edge="1" parent="mWMaIOMfKcrKjhwAHgYP-0" source="OFNBV_naRgIBBBlC_lx6-5" style="endArrow=block;endSize=9;verticalAlign=bottom;spacingBottom=2;edgeStyle=sequenceEdgeStyle;libavoidRouting=0;curved=0;rounded=0;fontSize=16;labelBackgroundColor=none;strokeWidth=1.5;strokeColor=light-dark(#333333,#cccccc);fontColor=light-dark(#333333,#cccccc);fontFamily=Trebuchet MS,Verdana,Arial,sans-serif;" target="OFNBV_naRgIBBBlC_lx6-6">
            <mxGeometry relative="1" as="geometry">
              <Array as="points">
                <mxPoint x="1200" y="411" />
              </Array>
              <mxPoint x="1056" y="411" as="sourcePoint" />
              <mxPoint x="1344" y="411" as="targetPoint" />
            </mxGeometry>
          </mxCell>
        </UserObject>
        <UserObject label="Save reduced stock" mermaidId="e:Pharmacy-&gt;Inventory#1" mermaidBaseStyle="endArrow=block;endSize=9;verticalAlign=bottom;spacingBottom=2;edgeStyle=sequenceEdgeStyle;libavoidRouting=0;curved=0;rounded=0;fontSize=16;labelBackgroundColor=none;strokeWidth=1.5;strokeColor=light-dark(#333333,#cccccc);fontColor=light-dark(#333333,#cccccc);fontFamily=Trebuchet MS,Verdana,Arial,sans-serif;" mermaidBaseValue="Save reduced stock" id="OFNBV_naRgIBBBlC_lx6-18">
          <mxCell edge="1" parent="mWMaIOMfKcrKjhwAHgYP-0" source="OFNBV_naRgIBBBlC_lx6-5" style="endArrow=block;endSize=9;verticalAlign=bottom;spacingBottom=2;edgeStyle=sequenceEdgeStyle;libavoidRouting=0;curved=0;rounded=0;fontSize=16;labelBackgroundColor=none;strokeWidth=1.5;strokeColor=light-dark(#333333,#cccccc);fontColor=light-dark(#333333,#cccccc);fontFamily=Trebuchet MS,Verdana,Arial,sans-serif;" target="OFNBV_naRgIBBBlC_lx6-6">
            <mxGeometry relative="1" as="geometry">
              <Array as="points">
                <mxPoint x="1200" y="457" />
              </Array>
              <mxPoint x="1056" y="457" as="sourcePoint" />
              <mxPoint x="1344" y="457" as="targetPoint" />
            </mxGeometry>
          </mxCell>
        </UserObject>
        <UserObject label="Save fulfillment record" mermaidId="e:Pharmacy-&gt;Dispenses#0" mermaidBaseStyle="endArrow=block;endSize=9;verticalAlign=bottom;spacingBottom=2;edgeStyle=sequenceEdgeStyle;libavoidRouting=0;curved=0;rounded=0;fontSize=16;labelBackgroundColor=none;strokeWidth=1.5;strokeColor=light-dark(#333333,#cccccc);fontColor=light-dark(#333333,#cccccc);fontFamily=Trebuchet MS,Verdana,Arial,sans-serif;" mermaidBaseValue="Save fulfillment record" id="OFNBV_naRgIBBBlC_lx6-19">
          <mxCell edge="1" parent="mWMaIOMfKcrKjhwAHgYP-0" source="OFNBV_naRgIBBBlC_lx6-5" style="endArrow=block;endSize=9;verticalAlign=bottom;spacingBottom=2;edgeStyle=sequenceEdgeStyle;libavoidRouting=0;curved=0;rounded=0;fontSize=16;labelBackgroundColor=none;strokeWidth=1.5;strokeColor=light-dark(#333333,#cccccc);fontColor=light-dark(#333333,#cccccc);fontFamily=Trebuchet MS,Verdana,Arial,sans-serif;" target="OFNBV_naRgIBBBlC_lx6-7">
            <mxGeometry relative="1" as="geometry">
              <Array as="points">
                <mxPoint x="1303" y="503" />
              </Array>
              <mxPoint x="1056" y="503" as="sourcePoint" />
              <mxPoint x="1550" y="503" as="targetPoint" />
            </mxGeometry>
          </mxCell>
        </UserObject>
        <UserObject label="updateMedicationCharge(record, medication)" mermaidId="e:Pharmacy-&gt;Billing#0" mermaidBaseStyle="endArrow=block;endSize=9;verticalAlign=bottom;spacingBottom=2;edgeStyle=sequenceEdgeStyle;libavoidRouting=0;curved=0;rounded=0;fontSize=16;labelBackgroundColor=none;strokeWidth=1.5;strokeColor=light-dark(#333333,#cccccc);fontColor=light-dark(#333333,#cccccc);fontFamily=Trebuchet MS,Verdana,Arial,sans-serif;" mermaidBaseValue="updateMedicationCharge(record, medication)" id="OFNBV_naRgIBBBlC_lx6-20">
          <mxCell edge="1" parent="mWMaIOMfKcrKjhwAHgYP-0" source="OFNBV_naRgIBBBlC_lx6-5" style="endArrow=block;endSize=9;verticalAlign=bottom;spacingBottom=2;edgeStyle=sequenceEdgeStyle;libavoidRouting=0;curved=0;rounded=0;fontSize=16;labelBackgroundColor=none;strokeWidth=1.5;strokeColor=light-dark(#333333,#cccccc);fontColor=light-dark(#333333,#cccccc);fontFamily=Trebuchet MS,Verdana,Arial,sans-serif;" target="OFNBV_naRgIBBBlC_lx6-8">
            <mxGeometry relative="1" as="geometry">
              <Array as="points">
                <mxPoint x="1403" y="549" />
              </Array>
              <mxPoint x="1056" y="549" as="sourcePoint" />
              <mxPoint x="1750" y="549" as="targetPoint" />
            </mxGeometry>
          </mxCell>
        </UserObject>
        <UserObject label="Replace medication charge line" mermaidId="e:Billing-&gt;Invoices#0" mermaidBaseStyle="endArrow=block;endSize=9;verticalAlign=bottom;spacingBottom=2;edgeStyle=sequenceEdgeStyle;libavoidRouting=0;curved=0;rounded=0;fontSize=16;labelBackgroundColor=none;strokeWidth=1.5;strokeColor=light-dark(#333333,#cccccc);fontColor=light-dark(#333333,#cccccc);fontFamily=Trebuchet MS,Verdana,Arial,sans-serif;" mermaidBaseValue="Replace medication charge line" id="OFNBV_naRgIBBBlC_lx6-21">
          <mxCell edge="1" parent="mWMaIOMfKcrKjhwAHgYP-0" source="OFNBV_naRgIBBBlC_lx6-8" style="endArrow=block;endSize=9;verticalAlign=bottom;spacingBottom=2;edgeStyle=sequenceEdgeStyle;libavoidRouting=0;curved=0;rounded=0;fontSize=16;labelBackgroundColor=none;strokeWidth=1.5;strokeColor=light-dark(#333333,#cccccc);fontColor=light-dark(#333333,#cccccc);fontFamily=Trebuchet MS,Verdana,Arial,sans-serif;" target="OFNBV_naRgIBBBlC_lx6-9">
            <mxGeometry relative="1" as="geometry">
              <Array as="points">
                <mxPoint x="1888" y="595" />
              </Array>
              <mxPoint x="1750" y="595" as="sourcePoint" />
              <mxPoint x="2025" y="595" as="targetPoint" />
            </mxGeometry>
          </mxCell>
        </UserObject>
        <UserObject label="Updated dispense status" mermaidId="e:Billing-&gt;UI#0" mermaidBaseStyle="dashed=1;fixDash=1;dashPattern=3 3;endArrow=block;endSize=9;verticalAlign=bottom;spacingBottom=2;edgeStyle=sequenceEdgeStyle;libavoidRouting=0;curved=0;rounded=0;fontSize=16;labelBackgroundColor=none;strokeWidth=1.5;strokeColor=light-dark(#333333,#cccccc);fontColor=light-dark(#333333,#cccccc);fontFamily=Trebuchet MS,Verdana,Arial,sans-serif;" mermaidBaseValue="Updated dispense status" id="OFNBV_naRgIBBBlC_lx6-22">
          <mxCell edge="1" parent="mWMaIOMfKcrKjhwAHgYP-0" source="OFNBV_naRgIBBBlC_lx6-8" style="dashed=1;fixDash=1;dashPattern=3 3;endArrow=block;endSize=9;verticalAlign=bottom;spacingBottom=2;edgeStyle=sequenceEdgeStyle;libavoidRouting=0;curved=0;rounded=0;fontSize=16;labelBackgroundColor=none;strokeWidth=1.5;strokeColor=light-dark(#333333,#cccccc);fontColor=light-dark(#333333,#cccccc);fontFamily=Trebuchet MS,Verdana,Arial,sans-serif;" target="OFNBV_naRgIBBBlC_lx6-3">
            <mxGeometry relative="1" as="geometry">
              <Array as="points">
                <mxPoint x="1096" y="641" />
              </Array>
              <mxPoint x="1750" y="641" as="sourcePoint" />
              <mxPoint x="442" y="641" as="targetPoint" />
            </mxGeometry>
          </mxCell>
        </UserObject>
        <UserObject label="Refresh stock and pending list" mermaidId="e:UI-&gt;Pharmacist#0" mermaidBaseStyle="dashed=1;fixDash=1;dashPattern=3 3;endArrow=block;endSize=9;verticalAlign=bottom;spacingBottom=2;edgeStyle=sequenceEdgeStyle;libavoidRouting=0;curved=0;rounded=0;fontSize=16;labelBackgroundColor=none;strokeWidth=1.5;strokeColor=light-dark(#333333,#cccccc);fontColor=light-dark(#333333,#cccccc);fontFamily=Trebuchet MS,Verdana,Arial,sans-serif;" mermaidBaseValue="Refresh stock and pending list" id="OFNBV_naRgIBBBlC_lx6-23">
          <mxCell edge="1" parent="mWMaIOMfKcrKjhwAHgYP-0" source="OFNBV_naRgIBBBlC_lx6-3" style="dashed=1;fixDash=1;dashPattern=3 3;endArrow=block;endSize=9;verticalAlign=bottom;spacingBottom=2;edgeStyle=sequenceEdgeStyle;libavoidRouting=0;curved=0;rounded=0;fontSize=16;labelBackgroundColor=none;strokeWidth=1.5;strokeColor=light-dark(#333333,#cccccc);fontColor=light-dark(#333333,#cccccc);fontFamily=Trebuchet MS,Verdana,Arial,sans-serif;" target="OFNBV_naRgIBBBlC_lx6-2">
            <mxGeometry relative="1" as="geometry">
              <Array as="points">
                <mxPoint x="264" y="687" />
              </Array>
              <mxPoint x="442" y="687" as="sourcePoint" />
              <mxPoint x="85" y="687" as="targetPoint" />
            </mxGeometry>
          </mxCell>
        </UserObject>
      </root>
    </mxGraphModel>
  </diagram>
</mxfile>

```

## Sequence: record payment

```drawio
<mxfile>
  <diagram id="7kQ0mG5z8hZH9L2-7XZL" name="Page-1">
    <mxGraphModel dx="2" dy="1" grid="0" gridSize="10" guides="1" tooltips="0" connect="0" arrows="0" fold="0" page="0" pageScale="1" pageWidth="850" pageHeight="1100" math="0" shadow="0">
      <root>
        <mxCell id="CxQoBL7L3l5_2H4OSK_t-0" />
        <mxCell id="CxQoBL7L3l5_2H4OSK_t-1" parent="CxQoBL7L3l5_2H4OSK_t-0" />
        <UserObject label="" mermaidData="{&#xa;  &quot;data&quot;: &quot;sequenceDiagram\r\n    actor Accountant\r\n    participant UI as PharmacyBillingPanel\r\n    participant Proxy as ProxyBillingService\r\n    participant Billing as BillingService\r\n    participant Invoice as Invoice\r\n    participant Store as Invoice Repository\r\n\r\n    Accountant-&gt;&gt;UI: Enter amount and payment method\r\n    UI-&gt;&gt;Proxy: recordPayment(invoiceId, paymentId, amount, method)\r\n    Proxy-&gt;&gt;Proxy: require ADMIN or ACCOUNTANT\r\n    Proxy-&gt;&gt;Billing: recordPayment(...)\r\n    Billing-&gt;&gt;Billing: lock invoice and check globally unique payment ID\r\n    Billing-&gt;&gt;Invoice: copy and validate amount &lt;= balance\r\n    Invoice-&gt;&gt;Invoice: Add payment and derive status\r\n    Billing-&gt;&gt;Store: Save updated invoice\r\n    Billing--&gt;&gt;UI: Recorded payment\r\n    UI--&gt;&gt;Accountant: Refresh balance and history&quot;,&#xa;  &quot;config&quot;: null&#xa;}" id="qM_j9BaMBi664beAVeQF-0">
          <mxCell connectable="0" parent="CxQoBL7L3l5_2H4OSK_t-1" style="group;transparentBounds=1;editIcon=1;lockedGroup=0;groupPadding=10;" vertex="1">
            <mxGeometry as="geometry" />
          </mxCell>
        </UserObject>
        <UserObject label="Accountant" mermaidId="n:Accountant" mermaidBaseStyle="html=1;shape=umlLifeline;perimeter=lifelinePerimeter;whiteSpace=wrap;container=1;dropTarget=0;collapsible=0;recursiveResize=0;outlineConnect=0;portConstraint=eastwest;newEdgeStyle={&quot;edgeStyle&quot;:&quot;sequenceEdgeStyle&quot;,&quot;libavoidRouting&quot;:0,&quot;curved&quot;:0,&quot;rounded&quot;:0};lifelineDashed=0;strokeWidth=2;rounded=1;absoluteArcSize=1;arcSize=6;lifelineColor=light-dark(#9370DB,#cccccc);participant=seqActorStick;verticalAlign=bottom;align=center;spacingBottom=4;size=90;lifelineMirror=1;fillColor=light-dark(#ECECFF,#1f2020);strokeColor=light-dark(#9370DB,#cccccc);fontColor=light-dark(#333333,#cccccc);fontFamily=Trebuchet MS,Verdana,Arial,sans-serif;fontSize=16;" mermaidBaseValue="Accountant" id="CxQoBL7L3l5_2H4OSK_t-2">
          <mxCell parent="qM_j9BaMBi664beAVeQF-0" style="html=1;shape=umlLifeline;perimeter=lifelinePerimeter;whiteSpace=wrap;container=1;dropTarget=0;collapsible=0;recursiveResize=0;outlineConnect=0;portConstraint=eastwest;newEdgeStyle={&quot;edgeStyle&quot;:&quot;sequenceEdgeStyle&quot;,&quot;libavoidRouting&quot;:0,&quot;curved&quot;:0,&quot;rounded&quot;:0};lifelineDashed=0;strokeWidth=2;rounded=1;absoluteArcSize=1;arcSize=6;lifelineColor=light-dark(#9370DB,#cccccc);participant=seqActorStick;verticalAlign=bottom;align=center;spacingBottom=4;size=90;lifelineMirror=1;fillColor=light-dark(#ECECFF,#1f2020);strokeColor=light-dark(#9370DB,#cccccc);fontColor=light-dark(#333333,#cccccc);fontFamily=Trebuchet MS,Verdana,Arial,sans-serif;fontSize=16;" vertex="1">
            <mxGeometry height="725" width="150" x="10" y="10" as="geometry" />
          </mxCell>
        </UserObject>
        <UserObject label="PharmacyBillingPanel" mermaidId="n:UI" mermaidBaseStyle="html=1;shape=umlLifeline;perimeter=lifelinePerimeter;whiteSpace=wrap;container=1;dropTarget=0;collapsible=0;recursiveResize=0;outlineConnect=0;portConstraint=eastwest;newEdgeStyle={&quot;edgeStyle&quot;:&quot;sequenceEdgeStyle&quot;,&quot;libavoidRouting&quot;:0,&quot;curved&quot;:0,&quot;rounded&quot;:0};lifelineDashed=0;strokeWidth=2;rounded=1;absoluteArcSize=1;arcSize=6;lifelineColor=light-dark(#9370DB,#cccccc);size=65;lifelineMirror=1;fillColor=light-dark(#ECECFF,#1f2020);strokeColor=light-dark(#9370DB,#cccccc);fontColor=light-dark(#333333,#cccccc);fontFamily=Trebuchet MS,Verdana,Arial,sans-serif;fontSize=16;" mermaidBaseValue="PharmacyBillingPanel" id="CxQoBL7L3l5_2H4OSK_t-3">
          <mxCell parent="qM_j9BaMBi664beAVeQF-0" style="html=1;shape=umlLifeline;perimeter=lifelinePerimeter;whiteSpace=wrap;container=1;dropTarget=0;collapsible=0;recursiveResize=0;outlineConnect=0;portConstraint=eastwest;newEdgeStyle={&quot;edgeStyle&quot;:&quot;sequenceEdgeStyle&quot;,&quot;libavoidRouting&quot;:0,&quot;curved&quot;:0,&quot;rounded&quot;:0};lifelineDashed=0;strokeWidth=2;rounded=1;absoluteArcSize=1;arcSize=6;lifelineColor=light-dark(#9370DB,#cccccc);size=65;lifelineMirror=1;fillColor=light-dark(#ECECFF,#1f2020);strokeColor=light-dark(#9370DB,#cccccc);fontColor=light-dark(#333333,#cccccc);fontFamily=Trebuchet MS,Verdana,Arial,sans-serif;fontSize=16;" vertex="1">
            <mxGeometry height="700" width="156" x="312" y="10" as="geometry" />
          </mxCell>
        </UserObject>
        <UserObject label="ProxyBillingService" mermaidId="n:Proxy" mermaidBaseStyle="html=1;shape=umlLifeline;perimeter=lifelinePerimeter;whiteSpace=wrap;container=1;dropTarget=0;collapsible=0;recursiveResize=0;outlineConnect=0;portConstraint=eastwest;newEdgeStyle={&quot;edgeStyle&quot;:&quot;sequenceEdgeStyle&quot;,&quot;libavoidRouting&quot;:0,&quot;curved&quot;:0,&quot;rounded&quot;:0};lifelineDashed=0;strokeWidth=2;rounded=1;absoluteArcSize=1;arcSize=6;lifelineColor=light-dark(#9370DB,#cccccc);size=65;lifelineMirror=1;fillColor=light-dark(#ECECFF,#1f2020);strokeColor=light-dark(#9370DB,#cccccc);fontColor=light-dark(#333333,#cccccc);fontFamily=Trebuchet MS,Verdana,Arial,sans-serif;fontSize=16;" mermaidBaseValue="ProxyBillingService" id="CxQoBL7L3l5_2H4OSK_t-4">
          <mxCell parent="qM_j9BaMBi664beAVeQF-0" style="html=1;shape=umlLifeline;perimeter=lifelinePerimeter;whiteSpace=wrap;container=1;dropTarget=0;collapsible=0;recursiveResize=0;outlineConnect=0;portConstraint=eastwest;newEdgeStyle={&quot;edgeStyle&quot;:&quot;sequenceEdgeStyle&quot;,&quot;libavoidRouting&quot;:0,&quot;curved&quot;:0,&quot;rounded&quot;:0};lifelineDashed=0;strokeWidth=2;rounded=1;absoluteArcSize=1;arcSize=6;lifelineColor=light-dark(#9370DB,#cccccc);size=65;lifelineMirror=1;fillColor=light-dark(#ECECFF,#1f2020);strokeColor=light-dark(#9370DB,#cccccc);fontColor=light-dark(#333333,#cccccc);fontFamily=Trebuchet MS,Verdana,Arial,sans-serif;fontSize=16;" vertex="1">
            <mxGeometry height="700" width="150" x="766" y="10" as="geometry" />
          </mxCell>
        </UserObject>
        <UserObject label="BillingService" mermaidId="n:Billing" mermaidBaseStyle="html=1;shape=umlLifeline;perimeter=lifelinePerimeter;whiteSpace=wrap;container=1;dropTarget=0;collapsible=0;recursiveResize=0;outlineConnect=0;portConstraint=eastwest;newEdgeStyle={&quot;edgeStyle&quot;:&quot;sequenceEdgeStyle&quot;,&quot;libavoidRouting&quot;:0,&quot;curved&quot;:0,&quot;rounded&quot;:0};lifelineDashed=0;strokeWidth=2;rounded=1;absoluteArcSize=1;arcSize=6;lifelineColor=light-dark(#9370DB,#cccccc);size=65;lifelineMirror=1;fillColor=light-dark(#ECECFF,#1f2020);strokeColor=light-dark(#9370DB,#cccccc);fontColor=light-dark(#333333,#cccccc);fontFamily=Trebuchet MS,Verdana,Arial,sans-serif;fontSize=16;" mermaidBaseValue="BillingService" id="CxQoBL7L3l5_2H4OSK_t-5">
          <mxCell parent="qM_j9BaMBi664beAVeQF-0" style="html=1;shape=umlLifeline;perimeter=lifelinePerimeter;whiteSpace=wrap;container=1;dropTarget=0;collapsible=0;recursiveResize=0;outlineConnect=0;portConstraint=eastwest;newEdgeStyle={&quot;edgeStyle&quot;:&quot;sequenceEdgeStyle&quot;,&quot;libavoidRouting&quot;:0,&quot;curved&quot;:0,&quot;rounded&quot;:0};lifelineDashed=0;strokeWidth=2;rounded=1;absoluteArcSize=1;arcSize=6;lifelineColor=light-dark(#9370DB,#cccccc);size=65;lifelineMirror=1;fillColor=light-dark(#ECECFF,#1f2020);strokeColor=light-dark(#9370DB,#cccccc);fontColor=light-dark(#333333,#cccccc);fontFamily=Trebuchet MS,Verdana,Arial,sans-serif;fontSize=16;" vertex="1">
            <mxGeometry height="700" width="150" x="966" y="10" as="geometry" />
          </mxCell>
        </UserObject>
        <UserObject label="Invoice" mermaidId="n:Invoice" mermaidBaseStyle="html=1;shape=umlLifeline;perimeter=lifelinePerimeter;whiteSpace=wrap;container=1;dropTarget=0;collapsible=0;recursiveResize=0;outlineConnect=0;portConstraint=eastwest;newEdgeStyle={&quot;edgeStyle&quot;:&quot;sequenceEdgeStyle&quot;,&quot;libavoidRouting&quot;:0,&quot;curved&quot;:0,&quot;rounded&quot;:0};lifelineDashed=0;strokeWidth=2;rounded=1;absoluteArcSize=1;arcSize=6;lifelineColor=light-dark(#9370DB,#cccccc);size=65;lifelineMirror=1;fillColor=light-dark(#ECECFF,#1f2020);strokeColor=light-dark(#9370DB,#cccccc);fontColor=light-dark(#333333,#cccccc);fontFamily=Trebuchet MS,Verdana,Arial,sans-serif;fontSize=16;" mermaidBaseValue="Invoice" id="CxQoBL7L3l5_2H4OSK_t-6">
          <mxCell parent="qM_j9BaMBi664beAVeQF-0" style="html=1;shape=umlLifeline;perimeter=lifelinePerimeter;whiteSpace=wrap;container=1;dropTarget=0;collapsible=0;recursiveResize=0;outlineConnect=0;portConstraint=eastwest;newEdgeStyle={&quot;edgeStyle&quot;:&quot;sequenceEdgeStyle&quot;,&quot;libavoidRouting&quot;:0,&quot;curved&quot;:0,&quot;rounded&quot;:0};lifelineDashed=0;strokeWidth=2;rounded=1;absoluteArcSize=1;arcSize=6;lifelineColor=light-dark(#9370DB,#cccccc);size=65;lifelineMirror=1;fillColor=light-dark(#ECECFF,#1f2020);strokeColor=light-dark(#9370DB,#cccccc);fontColor=light-dark(#333333,#cccccc);fontFamily=Trebuchet MS,Verdana,Arial,sans-serif;fontSize=16;" vertex="1">
            <mxGeometry height="700" width="150" x="1284" y="10" as="geometry" />
          </mxCell>
        </UserObject>
        <UserObject label="Invoice Repository" mermaidId="n:Store" mermaidBaseStyle="html=1;shape=umlLifeline;perimeter=lifelinePerimeter;whiteSpace=wrap;container=1;dropTarget=0;collapsible=0;recursiveResize=0;outlineConnect=0;portConstraint=eastwest;newEdgeStyle={&quot;edgeStyle&quot;:&quot;sequenceEdgeStyle&quot;,&quot;libavoidRouting&quot;:0,&quot;curved&quot;:0,&quot;rounded&quot;:0};lifelineDashed=0;strokeWidth=2;rounded=1;absoluteArcSize=1;arcSize=6;lifelineColor=light-dark(#9370DB,#cccccc);size=65;lifelineMirror=1;fillColor=light-dark(#ECECFF,#1f2020);strokeColor=light-dark(#9370DB,#cccccc);fontColor=light-dark(#333333,#cccccc);fontFamily=Trebuchet MS,Verdana,Arial,sans-serif;fontSize=16;" mermaidBaseValue="Invoice Repository" id="CxQoBL7L3l5_2H4OSK_t-7">
          <mxCell parent="qM_j9BaMBi664beAVeQF-0" style="html=1;shape=umlLifeline;perimeter=lifelinePerimeter;whiteSpace=wrap;container=1;dropTarget=0;collapsible=0;recursiveResize=0;outlineConnect=0;portConstraint=eastwest;newEdgeStyle={&quot;edgeStyle&quot;:&quot;sequenceEdgeStyle&quot;,&quot;libavoidRouting&quot;:0,&quot;curved&quot;:0,&quot;rounded&quot;:0};lifelineDashed=0;strokeWidth=2;rounded=1;absoluteArcSize=1;arcSize=6;lifelineColor=light-dark(#9370DB,#cccccc);size=65;lifelineMirror=1;fillColor=light-dark(#ECECFF,#1f2020);strokeColor=light-dark(#9370DB,#cccccc);fontColor=light-dark(#333333,#cccccc);fontFamily=Trebuchet MS,Verdana,Arial,sans-serif;fontSize=16;" vertex="1">
            <mxGeometry height="700" width="150" x="1484" y="10" as="geometry" />
          </mxCell>
        </UserObject>
        <UserObject label="Enter amount and payment method" mermaidId="e:Accountant-&gt;UI#0" mermaidBaseStyle="endArrow=block;endSize=9;verticalAlign=bottom;spacingBottom=2;edgeStyle=sequenceEdgeStyle;libavoidRouting=0;curved=0;rounded=0;fontSize=16;labelBackgroundColor=none;strokeWidth=1.5;strokeColor=light-dark(#333333,#cccccc);fontColor=light-dark(#333333,#cccccc);fontFamily=Trebuchet MS,Verdana,Arial,sans-serif;" mermaidBaseValue="Enter amount and payment method" id="CxQoBL7L3l5_2H4OSK_t-8">
          <mxCell edge="1" parent="qM_j9BaMBi664beAVeQF-0" source="CxQoBL7L3l5_2H4OSK_t-2" style="endArrow=block;endSize=9;verticalAlign=bottom;spacingBottom=2;edgeStyle=sequenceEdgeStyle;libavoidRouting=0;curved=0;rounded=0;fontSize=16;labelBackgroundColor=none;strokeWidth=1.5;strokeColor=light-dark(#333333,#cccccc);fontColor=light-dark(#333333,#cccccc);fontFamily=Trebuchet MS,Verdana,Arial,sans-serif;" target="CxQoBL7L3l5_2H4OSK_t-3">
            <mxGeometry relative="1" as="geometry">
              <Array as="points">
                <mxPoint x="238" y="121" />
              </Array>
              <mxPoint x="85" y="121" as="sourcePoint" />
              <mxPoint x="390" y="121" as="targetPoint" />
            </mxGeometry>
          </mxCell>
        </UserObject>
        <UserObject label="recordPayment(invoiceId, paymentId, amount, method)" mermaidId="e:UI-&gt;Proxy#0" mermaidBaseStyle="endArrow=block;endSize=9;verticalAlign=bottom;spacingBottom=2;edgeStyle=sequenceEdgeStyle;libavoidRouting=0;curved=0;rounded=0;fontSize=16;labelBackgroundColor=none;strokeWidth=1.5;strokeColor=light-dark(#333333,#cccccc);fontColor=light-dark(#333333,#cccccc);fontFamily=Trebuchet MS,Verdana,Arial,sans-serif;" mermaidBaseValue="recordPayment(invoiceId, paymentId, amount, method)" id="CxQoBL7L3l5_2H4OSK_t-9">
          <mxCell edge="1" parent="qM_j9BaMBi664beAVeQF-0" source="CxQoBL7L3l5_2H4OSK_t-3" style="endArrow=block;endSize=9;verticalAlign=bottom;spacingBottom=2;edgeStyle=sequenceEdgeStyle;libavoidRouting=0;curved=0;rounded=0;fontSize=16;labelBackgroundColor=none;strokeWidth=1.5;strokeColor=light-dark(#333333,#cccccc);fontColor=light-dark(#333333,#cccccc);fontFamily=Trebuchet MS,Verdana,Arial,sans-serif;" target="CxQoBL7L3l5_2H4OSK_t-4">
            <mxGeometry relative="1" as="geometry">
              <Array as="points">
                <mxPoint x="616" y="167" />
              </Array>
              <mxPoint x="390" y="167" as="sourcePoint" />
              <mxPoint x="841" y="167" as="targetPoint" />
            </mxGeometry>
          </mxCell>
        </UserObject>
        <UserObject label="" mermaidId="e:Proxy-&gt;Proxy#0" mermaidBaseStyle="edgeStyle=sequenceEdgeStyle;libavoidRouting=0;curved=1;endArrow=block;endSize=9;verticalAlign=bottom;align=center;fontSize=16;labelBackgroundColor=none;strokeWidth=1.5;strokeColor=light-dark(#333333,#cccccc);fontColor=light-dark(#333333,#cccccc);fontFamily=Trebuchet MS,Verdana,Arial,sans-serif;" mermaidBaseValue="" id="CxQoBL7L3l5_2H4OSK_t-10">
          <mxCell edge="1" parent="qM_j9BaMBi664beAVeQF-0" source="CxQoBL7L3l5_2H4OSK_t-4" style="edgeStyle=sequenceEdgeStyle;libavoidRouting=0;curved=1;endArrow=block;endSize=9;verticalAlign=bottom;align=center;fontSize=16;labelBackgroundColor=none;strokeWidth=1.5;strokeColor=light-dark(#333333,#cccccc);fontColor=light-dark(#333333,#cccccc);fontFamily=Trebuchet MS,Verdana,Arial,sans-serif;" target="CxQoBL7L3l5_2H4OSK_t-4">
            <mxGeometry relative="1" as="geometry">
              <Array as="points">
                <mxPoint x="876" y="213" />
                <mxPoint x="880" y="225" />
                <mxPoint x="876" y="237" />
              </Array>
              <mxPoint x="841" y="213" as="sourcePoint" />
              <mxPoint x="841" y="237" as="targetPoint" />
            </mxGeometry>
          </mxCell>
        </UserObject>
        <mxCell id="CxQoBL7L3l5_2H4OSK_t-11" parent="qM_j9BaMBi664beAVeQF-0" style="text;html=1;strokeColor=none;fillColor=none;align=center;verticalAlign=middle;fontFamily=Trebuchet MS,Verdana,Arial,sans-serif;fontSize=16;fontColor=light-dark(#333333,#cccccc);" value="require ADMIN or ACCOUNTANT" vertex="1">
          <mxGeometry height="18" width="200" x="741" y="187" as="geometry" />
        </mxCell>
        <UserObject label="recordPayment(...)" mermaidId="e:Proxy-&gt;Billing#0" mermaidBaseStyle="endArrow=block;endSize=9;verticalAlign=bottom;spacingBottom=2;edgeStyle=sequenceEdgeStyle;libavoidRouting=0;curved=0;rounded=0;fontSize=16;labelBackgroundColor=none;strokeWidth=1.5;strokeColor=light-dark(#333333,#cccccc);fontColor=light-dark(#333333,#cccccc);fontFamily=Trebuchet MS,Verdana,Arial,sans-serif;" mermaidBaseValue="recordPayment(...)" id="CxQoBL7L3l5_2H4OSK_t-12">
          <mxCell edge="1" parent="qM_j9BaMBi664beAVeQF-0" source="CxQoBL7L3l5_2H4OSK_t-4" style="endArrow=block;endSize=9;verticalAlign=bottom;spacingBottom=2;edgeStyle=sequenceEdgeStyle;libavoidRouting=0;curved=0;rounded=0;fontSize=16;labelBackgroundColor=none;strokeWidth=1.5;strokeColor=light-dark(#333333,#cccccc);fontColor=light-dark(#333333,#cccccc);fontFamily=Trebuchet MS,Verdana,Arial,sans-serif;" target="CxQoBL7L3l5_2H4OSK_t-5">
            <mxGeometry relative="1" as="geometry">
              <Array as="points">
                <mxPoint x="941" y="289" />
              </Array>
              <mxPoint x="841" y="289" as="sourcePoint" />
              <mxPoint x="1041" y="289" as="targetPoint" />
            </mxGeometry>
          </mxCell>
        </UserObject>
        <UserObject label="" mermaidId="e:Billing-&gt;Billing#0" mermaidBaseStyle="edgeStyle=sequenceEdgeStyle;libavoidRouting=0;curved=1;endArrow=block;endSize=9;verticalAlign=bottom;align=center;fontSize=16;labelBackgroundColor=none;strokeWidth=1.5;strokeColor=light-dark(#333333,#cccccc);fontColor=light-dark(#333333,#cccccc);fontFamily=Trebuchet MS,Verdana,Arial,sans-serif;" mermaidBaseValue="" id="CxQoBL7L3l5_2H4OSK_t-13">
          <mxCell edge="1" parent="qM_j9BaMBi664beAVeQF-0" source="CxQoBL7L3l5_2H4OSK_t-5" style="edgeStyle=sequenceEdgeStyle;libavoidRouting=0;curved=1;endArrow=block;endSize=9;verticalAlign=bottom;align=center;fontSize=16;labelBackgroundColor=none;strokeWidth=1.5;strokeColor=light-dark(#333333,#cccccc);fontColor=light-dark(#333333,#cccccc);fontFamily=Trebuchet MS,Verdana,Arial,sans-serif;" target="CxQoBL7L3l5_2H4OSK_t-5">
            <mxGeometry relative="1" as="geometry">
              <Array as="points">
                <mxPoint x="1076" y="335" />
                <mxPoint x="1080" y="347" />
                <mxPoint x="1076" y="359" />
              </Array>
              <mxPoint x="1041" y="335" as="sourcePoint" />
              <mxPoint x="1041" y="359" as="targetPoint" />
            </mxGeometry>
          </mxCell>
        </UserObject>
        <mxCell id="CxQoBL7L3l5_2H4OSK_t-14" parent="qM_j9BaMBi664beAVeQF-0" style="text;html=1;strokeColor=none;fillColor=none;align=center;verticalAlign=middle;fontFamily=Trebuchet MS,Verdana,Arial,sans-serif;fontSize=16;fontColor=light-dark(#333333,#cccccc);" value="lock invoice and check globally unique payment ID" vertex="1">
          <mxGeometry height="18" width="200" x="941" y="309" as="geometry" />
        </mxCell>
        <UserObject label="copy and validate amount &lt;= balance" mermaidId="e:Billing-&gt;Invoice#0" mermaidBaseStyle="endArrow=block;endSize=9;verticalAlign=bottom;spacingBottom=2;edgeStyle=sequenceEdgeStyle;libavoidRouting=0;curved=0;rounded=0;fontSize=16;labelBackgroundColor=none;strokeWidth=1.5;strokeColor=light-dark(#333333,#cccccc);fontColor=light-dark(#333333,#cccccc);fontFamily=Trebuchet MS,Verdana,Arial,sans-serif;" mermaidBaseValue="copy and validate amount &lt;= balance" id="CxQoBL7L3l5_2H4OSK_t-15">
          <mxCell edge="1" parent="qM_j9BaMBi664beAVeQF-0" source="CxQoBL7L3l5_2H4OSK_t-5" style="endArrow=block;endSize=9;verticalAlign=bottom;spacingBottom=2;edgeStyle=sequenceEdgeStyle;libavoidRouting=0;curved=0;rounded=0;fontSize=16;labelBackgroundColor=none;strokeWidth=1.5;strokeColor=light-dark(#333333,#cccccc);fontColor=light-dark(#333333,#cccccc);fontFamily=Trebuchet MS,Verdana,Arial,sans-serif;" target="CxQoBL7L3l5_2H4OSK_t-6">
            <mxGeometry relative="1" as="geometry">
              <Array as="points">
                <mxPoint x="1200" y="411" />
              </Array>
              <mxPoint x="1041" y="411" as="sourcePoint" />
              <mxPoint x="1359" y="411" as="targetPoint" />
            </mxGeometry>
          </mxCell>
        </UserObject>
        <UserObject label="" mermaidId="e:Invoice-&gt;Invoice#0" mermaidBaseStyle="edgeStyle=sequenceEdgeStyle;libavoidRouting=0;curved=1;endArrow=block;endSize=9;verticalAlign=bottom;align=center;fontSize=16;labelBackgroundColor=none;strokeWidth=1.5;strokeColor=light-dark(#333333,#cccccc);fontColor=light-dark(#333333,#cccccc);fontFamily=Trebuchet MS,Verdana,Arial,sans-serif;" mermaidBaseValue="" id="CxQoBL7L3l5_2H4OSK_t-16">
          <mxCell edge="1" parent="qM_j9BaMBi664beAVeQF-0" source="CxQoBL7L3l5_2H4OSK_t-6" style="edgeStyle=sequenceEdgeStyle;libavoidRouting=0;curved=1;endArrow=block;endSize=9;verticalAlign=bottom;align=center;fontSize=16;labelBackgroundColor=none;strokeWidth=1.5;strokeColor=light-dark(#333333,#cccccc);fontColor=light-dark(#333333,#cccccc);fontFamily=Trebuchet MS,Verdana,Arial,sans-serif;" target="CxQoBL7L3l5_2H4OSK_t-6">
            <mxGeometry relative="1" as="geometry">
              <Array as="points">
                <mxPoint x="1394" y="457" />
                <mxPoint x="1398" y="469" />
                <mxPoint x="1394" y="481" />
              </Array>
              <mxPoint x="1359" y="457" as="sourcePoint" />
              <mxPoint x="1359" y="481" as="targetPoint" />
            </mxGeometry>
          </mxCell>
        </UserObject>
        <mxCell id="CxQoBL7L3l5_2H4OSK_t-17" parent="qM_j9BaMBi664beAVeQF-0" style="text;html=1;strokeColor=none;fillColor=none;align=center;verticalAlign=middle;fontFamily=Trebuchet MS,Verdana,Arial,sans-serif;fontSize=16;fontColor=light-dark(#333333,#cccccc);" value="Add payment and derive status" vertex="1">
          <mxGeometry height="18" width="200" x="1259" y="431" as="geometry" />
        </mxCell>
        <UserObject label="Save updated invoice" mermaidId="e:Billing-&gt;Store#0" mermaidBaseStyle="endArrow=block;endSize=9;verticalAlign=bottom;spacingBottom=2;edgeStyle=sequenceEdgeStyle;libavoidRouting=0;curved=0;rounded=0;fontSize=16;labelBackgroundColor=none;strokeWidth=1.5;strokeColor=light-dark(#333333,#cccccc);fontColor=light-dark(#333333,#cccccc);fontFamily=Trebuchet MS,Verdana,Arial,sans-serif;" mermaidBaseValue="Save updated invoice" id="CxQoBL7L3l5_2H4OSK_t-18">
          <mxCell edge="1" parent="qM_j9BaMBi664beAVeQF-0" source="CxQoBL7L3l5_2H4OSK_t-5" style="endArrow=block;endSize=9;verticalAlign=bottom;spacingBottom=2;edgeStyle=sequenceEdgeStyle;libavoidRouting=0;curved=0;rounded=0;fontSize=16;labelBackgroundColor=none;strokeWidth=1.5;strokeColor=light-dark(#333333,#cccccc);fontColor=light-dark(#333333,#cccccc);fontFamily=Trebuchet MS,Verdana,Arial,sans-serif;" target="CxQoBL7L3l5_2H4OSK_t-7">
            <mxGeometry relative="1" as="geometry">
              <Array as="points">
                <mxPoint x="1300" y="533" />
              </Array>
              <mxPoint x="1041" y="533" as="sourcePoint" />
              <mxPoint x="1559" y="533" as="targetPoint" />
            </mxGeometry>
          </mxCell>
        </UserObject>
        <UserObject label="Recorded payment" mermaidId="e:Billing-&gt;UI#0" mermaidBaseStyle="dashed=1;fixDash=1;dashPattern=3 3;endArrow=block;endSize=9;verticalAlign=bottom;spacingBottom=2;edgeStyle=sequenceEdgeStyle;libavoidRouting=0;curved=0;rounded=0;fontSize=16;labelBackgroundColor=none;strokeWidth=1.5;strokeColor=light-dark(#333333,#cccccc);fontColor=light-dark(#333333,#cccccc);fontFamily=Trebuchet MS,Verdana,Arial,sans-serif;" mermaidBaseValue="Recorded payment" id="CxQoBL7L3l5_2H4OSK_t-19">
          <mxCell edge="1" parent="qM_j9BaMBi664beAVeQF-0" source="CxQoBL7L3l5_2H4OSK_t-5" style="dashed=1;fixDash=1;dashPattern=3 3;endArrow=block;endSize=9;verticalAlign=bottom;spacingBottom=2;edgeStyle=sequenceEdgeStyle;libavoidRouting=0;curved=0;rounded=0;fontSize=16;labelBackgroundColor=none;strokeWidth=1.5;strokeColor=light-dark(#333333,#cccccc);fontColor=light-dark(#333333,#cccccc);fontFamily=Trebuchet MS,Verdana,Arial,sans-serif;" target="CxQoBL7L3l5_2H4OSK_t-3">
            <mxGeometry relative="1" as="geometry">
              <Array as="points">
                <mxPoint x="716" y="579" />
              </Array>
              <mxPoint x="1041" y="579" as="sourcePoint" />
              <mxPoint x="390" y="579" as="targetPoint" />
            </mxGeometry>
          </mxCell>
        </UserObject>
        <UserObject label="Refresh balance and history" mermaidId="e:UI-&gt;Accountant#0" mermaidBaseStyle="dashed=1;fixDash=1;dashPattern=3 3;endArrow=block;endSize=9;verticalAlign=bottom;spacingBottom=2;edgeStyle=sequenceEdgeStyle;libavoidRouting=0;curved=0;rounded=0;fontSize=16;labelBackgroundColor=none;strokeWidth=1.5;strokeColor=light-dark(#333333,#cccccc);fontColor=light-dark(#333333,#cccccc);fontFamily=Trebuchet MS,Verdana,Arial,sans-serif;" mermaidBaseValue="Refresh balance and history" id="CxQoBL7L3l5_2H4OSK_t-20">
          <mxCell edge="1" parent="qM_j9BaMBi664beAVeQF-0" source="CxQoBL7L3l5_2H4OSK_t-3" style="dashed=1;fixDash=1;dashPattern=3 3;endArrow=block;endSize=9;verticalAlign=bottom;spacingBottom=2;edgeStyle=sequenceEdgeStyle;libavoidRouting=0;curved=0;rounded=0;fontSize=16;labelBackgroundColor=none;strokeWidth=1.5;strokeColor=light-dark(#333333,#cccccc);fontColor=light-dark(#333333,#cccccc);fontFamily=Trebuchet MS,Verdana,Arial,sans-serif;" target="CxQoBL7L3l5_2H4OSK_t-2">
            <mxGeometry relative="1" as="geometry">
              <Array as="points">
                <mxPoint x="238" y="625" />
              </Array>
              <mxPoint x="390" y="625" as="sourcePoint" />
              <mxPoint x="85" y="625" as="targetPoint" />
            </mxGeometry>
          </mxCell>
        </UserObject>
      </root>
    </mxGraphModel>
  </diagram>
</mxfile>

```

## State: invoice lifecycle

```drawio
<mxfile>
  <diagram id="WP_3kkp0_69wxMst1Vpt" name="Page-1">
    <mxGraphModel dx="111" dy="1" grid="0" gridSize="10" guides="1" tooltips="0" connect="0" arrows="0" fold="0" page="0" pageScale="1" pageWidth="850" pageHeight="1100" math="0" shadow="0">
      <root>
        <mxCell id="7FHaNUoVyhCpU11Ck7u4-0" />
        <mxCell id="7FHaNUoVyhCpU11Ck7u4-1" parent="7FHaNUoVyhCpU11Ck7u4-0" />
        <UserObject label="" mermaidData="{&#xa;  &quot;data&quot;: &quot;stateDiagram-v2\r\n    [*] --&gt; UNPAID: Invoice created\r\n    UNPAID --&gt; PARTIALLY_PAID: Valid payment below balance\r\n    UNPAID --&gt; PAID: Valid payment equals balance\r\n    PARTIALLY_PAID --&gt; PARTIALLY_PAID: Further valid partial payment\r\n    PARTIALLY_PAID --&gt; PAID: Valid payment settles balance\r\n    PAID --&gt; PAID: Duplicate/overpayment rejected; state unchanged&quot;,&#xa;  &quot;config&quot;: null&#xa;}" id="ahIrpVYS9YmynmKqdqzU-0">
          <mxCell connectable="0" parent="7FHaNUoVyhCpU11Ck7u4-1" style="group;transparentBounds=1;editIcon=1;lockedGroup=0;groupPadding=10;" vertex="1">
            <mxGeometry as="geometry" />
          </mxCell>
        </UserObject>
        <UserObject label="" mermaidId="n:root_start" mermaidBaseStyle="ellipse;html=1;fillColor=light-dark(#333333,#cccccc);strokeColor=light-dark(#333333,#cccccc);fontColor=light-dark(#333333,#cccccc);fontFamily=Trebuchet MS,Verdana,Arial,sans-serif;fontSize=16;" mermaidBaseValue="" id="7FHaNUoVyhCpU11Ck7u4-2">
          <mxCell parent="ahIrpVYS9YmynmKqdqzU-0" style="ellipse;html=1;fillColor=light-dark(#333333,#cccccc);strokeColor=light-dark(#333333,#cccccc);fontColor=light-dark(#333333,#cccccc);fontFamily=Trebuchet MS,Verdana,Arial,sans-serif;fontSize=16;" vertex="1">
            <mxGeometry height="14" width="14" x="130" y="10" as="geometry" />
          </mxCell>
        </UserObject>
        <UserObject label="UNPAID" mermaidId="n:UNPAID" mermaidBaseStyle="rounded=1;absoluteArcSize=1;arcSize=10;html=1;whiteSpace=wrap;strokeWidth=1;fillColor=light-dark(#ECECFF,#1f2020);strokeColor=light-dark(#9370DB,#cccccc);fontColor=light-dark(#333333,#cccccc);fontFamily=Trebuchet MS,Verdana,Arial,sans-serif;fontSize=16;" mermaidBaseValue="UNPAID" id="7FHaNUoVyhCpU11Ck7u4-3">
          <mxCell parent="ahIrpVYS9YmynmKqdqzU-0" style="rounded=1;absoluteArcSize=1;arcSize=10;html=1;whiteSpace=wrap;strokeWidth=1;fillColor=light-dark(#ECECFF,#1f2020);strokeColor=light-dark(#9370DB,#cccccc);fontColor=light-dark(#333333,#cccccc);fontFamily=Trebuchet MS,Verdana,Arial,sans-serif;fontSize=16;" vertex="1">
            <mxGeometry height="40" width="67" x="104" y="93" as="geometry" />
          </mxCell>
        </UserObject>
        <UserObject label="PARTIALLY_PAID" mermaidId="n:PARTIALLY_PAID" mermaidBaseStyle="rounded=1;absoluteArcSize=1;arcSize=10;html=1;whiteSpace=wrap;strokeWidth=1;fillColor=light-dark(#ECECFF,#1f2020);strokeColor=light-dark(#9370DB,#cccccc);fontColor=light-dark(#333333,#cccccc);fontFamily=Trebuchet MS,Verdana,Arial,sans-serif;fontSize=16;" mermaidBaseValue="PARTIALLY_PAID" id="7FHaNUoVyhCpU11Ck7u4-4">
          <mxCell parent="ahIrpVYS9YmynmKqdqzU-0" style="rounded=1;absoluteArcSize=1;arcSize=10;html=1;whiteSpace=wrap;strokeWidth=1;fillColor=light-dark(#ECECFF,#1f2020);strokeColor=light-dark(#9370DB,#cccccc);fontColor=light-dark(#333333,#cccccc);fontFamily=Trebuchet MS,Verdana,Arial,sans-serif;fontSize=16;" vertex="1">
            <mxGeometry height="40" width="127" x="238" y="202" as="geometry" />
          </mxCell>
        </UserObject>
        <UserObject label="PAID" mermaidId="n:PAID" mermaidBaseStyle="rounded=1;absoluteArcSize=1;arcSize=10;html=1;whiteSpace=wrap;strokeWidth=1;fillColor=light-dark(#ECECFF,#1f2020);strokeColor=light-dark(#9370DB,#cccccc);fontColor=light-dark(#333333,#cccccc);fontFamily=Trebuchet MS,Verdana,Arial,sans-serif;fontSize=16;" mermaidBaseValue="PAID" id="7FHaNUoVyhCpU11Ck7u4-5">
          <mxCell parent="ahIrpVYS9YmynmKqdqzU-0" style="rounded=1;absoluteArcSize=1;arcSize=10;html=1;whiteSpace=wrap;strokeWidth=1;fillColor=light-dark(#ECECFF,#1f2020);strokeColor=light-dark(#9370DB,#cccccc);fontColor=light-dark(#333333,#cccccc);fontFamily=Trebuchet MS,Verdana,Arial,sans-serif;fontSize=16;" vertex="1">
            <mxGeometry height="40" width="47" x="50" y="311" as="geometry" />
          </mxCell>
        </UserObject>
        <UserObject label="Invoice created" mermaidId="e:root_start-&gt;UNPAID#0" mermaidBaseStyle="curved=1;startArrow=none;endArrow=classic;endSize=9;fillColor=none;strokeColor=light-dark(#333333,#cccccc);html=1;fontSize=16;labelBackgroundColor=#E8E8E88D;fontFamily=Trebuchet MS,Verdana,Arial,sans-serif;fontColor=light-dark(#333333,#cccccc);exitX=0.5;exitY=1;entryX=0.5;entryY=0;" mermaidBaseValue="Invoice created" id="7FHaNUoVyhCpU11Ck7u4-6">
          <mxCell edge="1" parent="ahIrpVYS9YmynmKqdqzU-0" source="7FHaNUoVyhCpU11Ck7u4-2" style="curved=1;startArrow=none;endArrow=classic;endSize=9;fillColor=none;strokeColor=light-dark(#333333,#cccccc);html=1;fontSize=16;labelBackgroundColor=#E8E8E88D;fontFamily=Trebuchet MS,Verdana,Arial,sans-serif;fontColor=light-dark(#333333,#cccccc);exitX=0.5;exitY=1;entryX=0.5;entryY=0;" target="7FHaNUoVyhCpU11Ck7u4-3">
            <mxGeometry relative="1" as="geometry">
              <Array as="points" />
            </mxGeometry>
          </mxCell>
        </UserObject>
        <UserObject label="Valid payment below balance" mermaidId="e:UNPAID-&gt;PARTIALLY_PAID#0" mermaidBaseStyle="curved=1;startArrow=none;endArrow=classic;endSize=9;fillColor=none;strokeColor=light-dark(#333333,#cccccc);html=1;fontSize=16;labelBackgroundColor=#E8E8E88D;fontFamily=Trebuchet MS,Verdana,Arial,sans-serif;fontColor=light-dark(#333333,#cccccc);exitX=1;exitY=0.78;entryX=0.5;entryY=0;" mermaidBaseValue="Valid payment below balance" id="7FHaNUoVyhCpU11Ck7u4-7">
          <mxCell edge="1" parent="ahIrpVYS9YmynmKqdqzU-0" source="7FHaNUoVyhCpU11Ck7u4-3" style="curved=1;startArrow=none;endArrow=classic;endSize=9;fillColor=none;strokeColor=light-dark(#333333,#cccccc);html=1;fontSize=16;labelBackgroundColor=#E8E8E88D;fontFamily=Trebuchet MS,Verdana,Arial,sans-serif;fontColor=light-dark(#333333,#cccccc);exitX=1;exitY=0.78;entryX=0.5;entryY=0;" target="7FHaNUoVyhCpU11Ck7u4-4">
            <mxGeometry relative="1" as="geometry">
              <Array as="points">
                <mxPoint x="301" y="168" />
              </Array>
            </mxGeometry>
          </mxCell>
        </UserObject>
        <UserObject label="Valid payment equals balance" mermaidId="e:UNPAID-&gt;PAID#0" mermaidBaseStyle="curved=1;startArrow=none;endArrow=classic;endSize=9;fillColor=none;strokeColor=light-dark(#333333,#cccccc);html=1;fontSize=16;labelBackgroundColor=#E8E8E88D;fontFamily=Trebuchet MS,Verdana,Arial,sans-serif;fontColor=light-dark(#333333,#cccccc);exitX=0;exitY=0.85;entryX=0;entryY=0;" mermaidBaseValue="Valid payment equals balance" id="7FHaNUoVyhCpU11Ck7u4-8">
          <mxCell edge="1" parent="ahIrpVYS9YmynmKqdqzU-0" source="7FHaNUoVyhCpU11Ck7u4-3" style="curved=1;startArrow=none;endArrow=classic;endSize=9;fillColor=none;strokeColor=light-dark(#333333,#cccccc);html=1;fontSize=16;labelBackgroundColor=#E8E8E88D;fontFamily=Trebuchet MS,Verdana,Arial,sans-serif;fontColor=light-dark(#333333,#cccccc);exitX=0;exitY=0.85;entryX=0;entryY=0;" target="7FHaNUoVyhCpU11Ck7u4-5">
            <mxGeometry relative="1" as="geometry">
              <Array as="points">
                <mxPoint x="10" y="168" />
                <mxPoint x="10" y="222" />
                <mxPoint x="10" y="277" />
              </Array>
            </mxGeometry>
          </mxCell>
        </UserObject>
        <UserObject label="Further valid partial payment" mermaidId="e:PARTIALLY_PAID-&gt;PARTIALLY_PAID#0" mermaidBaseStyle="curved=1;startArrow=none;endArrow=classic;endSize=9;fillColor=none;strokeColor=light-dark(#333333,#cccccc);html=1;fontSize=16;labelBackgroundColor=#E8E8E88D;fontFamily=Trebuchet MS,Verdana,Arial,sans-serif;fontColor=light-dark(#333333,#cccccc);exitX=0.5;exitY=0.5;entryX=0.5;entryY=0.5;" mermaidBaseValue="Further valid partial payment" id="7FHaNUoVyhCpU11Ck7u4-9">
          <mxCell edge="1" parent="ahIrpVYS9YmynmKqdqzU-0" source="7FHaNUoVyhCpU11Ck7u4-4" style="startArrow=none;endArrow=classic;endSize=9;fillColor=none;strokeColor=light-dark(#333333,#cccccc);html=1;fontSize=16;labelBackgroundColor=#E8E8E88D;fontFamily=Trebuchet MS,Verdana,Arial,sans-serif;fontColor=light-dark(#333333,#cccccc);curved=0;rounded=1;arcSize=20;exitX=0.104;exitY=1;entryX=0.892;entryY=1;" target="7FHaNUoVyhCpU11Ck7u4-4">
            <mxGeometry relative="1" as="geometry">
              <mxPoint y="14" as="offset" />
              <Array as="points">
                <mxPoint x="251.25" y="266" />
                <mxPoint x="351.25" y="266" />
              </Array>
            </mxGeometry>
          </mxCell>
        </UserObject>
        <UserObject label="Valid payment settles balance" mermaidId="e:PARTIALLY_PAID-&gt;PAID#0" mermaidBaseStyle="curved=1;startArrow=none;endArrow=classic;endSize=9;fillColor=none;strokeColor=light-dark(#333333,#cccccc);html=1;fontSize=16;labelBackgroundColor=#E8E8E88D;fontFamily=Trebuchet MS,Verdana,Arial,sans-serif;fontColor=light-dark(#333333,#cccccc);exitX=0.13;exitY=1;entryX=1;entryY=0.18;" mermaidBaseValue="Valid payment settles balance" id="7FHaNUoVyhCpU11Ck7u4-10">
          <mxCell edge="1" parent="ahIrpVYS9YmynmKqdqzU-0" source="7FHaNUoVyhCpU11Ck7u4-4" style="curved=1;startArrow=none;endArrow=classic;endSize=9;fillColor=none;strokeColor=light-dark(#333333,#cccccc);html=1;fontSize=16;labelBackgroundColor=#E8E8E88D;fontFamily=Trebuchet MS,Verdana,Arial,sans-serif;fontColor=light-dark(#333333,#cccccc);exitX=0.13;exitY=1;entryX=1;entryY=0.18;" target="7FHaNUoVyhCpU11Ck7u4-5">
            <mxGeometry relative="1" as="geometry">
              <Array as="points">
                <mxPoint x="174" y="277" />
              </Array>
            </mxGeometry>
          </mxCell>
        </UserObject>
        <UserObject label="Duplicate/overpayment rejected; state unchanged" mermaidId="e:PAID-&gt;PAID#0" mermaidBaseStyle="curved=1;startArrow=none;endArrow=classic;endSize=9;fillColor=none;strokeColor=light-dark(#333333,#cccccc);html=1;fontSize=16;labelBackgroundColor=#E8E8E88D;fontFamily=Trebuchet MS,Verdana,Arial,sans-serif;fontColor=light-dark(#333333,#cccccc);exitX=0.5;exitY=0.5;entryX=0.5;entryY=0.5;" mermaidBaseValue="Duplicate/overpayment rejected; state unchanged" id="7FHaNUoVyhCpU11Ck7u4-11">
          <mxCell edge="1" parent="ahIrpVYS9YmynmKqdqzU-0" source="7FHaNUoVyhCpU11Ck7u4-5" style="startArrow=none;endArrow=classic;endSize=9;fillColor=none;strokeColor=light-dark(#333333,#cccccc);html=1;fontSize=16;labelBackgroundColor=#E8E8E88D;fontFamily=Trebuchet MS,Verdana,Arial,sans-serif;fontColor=light-dark(#333333,#cccccc);curved=0;rounded=1;arcSize=20;exitX=0.095;exitY=1;entryX=0.895;entryY=1;" target="7FHaNUoVyhCpU11Ck7u4-5">
            <mxGeometry relative="1" as="geometry">
              <mxPoint y="14" as="offset" />
              <Array as="points">
                <mxPoint x="54.44999999999999" y="375" />
                <mxPoint x="92.05000000000001" y="375" />
              </Array>
            </mxGeometry>
          </mxCell>
        </UserObject>
      </root>
    </mxGraphModel>
  </diagram>
</mxfile>

```

The payment status is derived from persisted charges and payments, rather than stored as independently mutable state. This keeps the status consistent after discounts, extra charges, medication updates, and payments.
