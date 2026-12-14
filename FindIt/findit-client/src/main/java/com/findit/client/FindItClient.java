package com.findit.client;

import com.fasterxml.jackson.databind.JsonNode;
import javafx.application.Application;import javafx.application.Platform;import javafx.geometry.*;import javafx.scene.*;import javafx.scene.control.*;import javafx.scene.layout.*;import javafx.stage.*;import javafx.scene.paint.Color;import javafx.scene.image.*;import javafx.animation.*;import javafx.util.Duration;import java.nio.file.*;
import java.util.*;import java.util.concurrent.*;import java.util.function.Consumer;

public class FindItClient extends Application {
 private Stage stage; private String role="STUDENT",email="",fullName=""; private Timeline notificationTimer; private Label notificationBadge; private Button notificationButton;
 private final String purple="#8056D5",navy="#17152D",bg="#F5F3FA",muted="#77738B";
 @Override public void start(Stage s){stage=s;stage.setTitle("FindIt | Campus Lost & Found");login();}
 private void login(){
  VBox root=new VBox(18);root.setAlignment(Pos.CENTER);root.setPadding(new Insets(42));
  root.setStyle("-fx-background-color:linear-gradient(to bottom right,#17152D,#34245A,#4A3474);");
  VBox card=new VBox(14);card.setAlignment(Pos.CENTER_LEFT);card.setPadding(new Insets(34));card.setMaxWidth(430);
  card.setStyle("-fx-background-color:white;-fx-background-radius:20;-fx-effect:dropshadow(gaussian,rgba(0,0,0,.24),28,0,0,10);");
  Label mark=new Label("F");mark.setMinSize(48,48);mark.setAlignment(Pos.CENTER);
  mark.setStyle("-fx-background-color:#8056D5;-fx-background-radius:14;-fx-text-fill:white;-fx-font-size:25px;-fx-font-weight:bold;");
  Label brand=new Label("FindIt");brand.setStyle("-fx-text-fill:#211B35;-fx-font-size:30px;-fx-font-weight:800;");
  Label sub=new Label("Campus Lost & Found");sub.setStyle("-fx-text-fill:#77738B;-fx-font-size:14px;");
  Label welcome=new Label("Welcome back");welcome.setStyle("-fx-text-fill:#29243A;-fx-font-size:21px;-fx-font-weight:bold;");
  Label hint=new Label("Sign in to manage your campus reports and claims.");hint.setStyle("-fx-text-fill:#77738B;");
  TextField mail=new TextField();mail.setPromptText("University email");mail.setMaxWidth(Double.MAX_VALUE);mail.setPrefHeight(44);
  PasswordField pass=new PasswordField();pass.setPromptText("Password");pass.setMaxWidth(Double.MAX_VALUE);pass.setPrefHeight(44);
  Button sign=primary("Sign in");sign.setMaxWidth(Double.MAX_VALUE);sign.setPrefHeight(44);
  Button reg=secondary("Create student account");reg.setMaxWidth(Double.MAX_VALUE);reg.setPrefHeight(42);
  Label msg=new Label();msg.setStyle("-fx-text-fill:#B42345;");
  sign.setOnAction(e->{runAsync(sign,()->Api.post("/auth/login",Map.of("email",mail.getText(),"password",pass.getText())),n->{msg.setText("");accept(n);},msg);});
  reg.setOnAction(e->registerDialog());
  HBox brandRow=new HBox(12,mark,new VBox(2,brand,sub));brandRow.setAlignment(Pos.CENTER_LEFT);
  card.getChildren().addAll(brandRow,new Separator(),welcome,hint,new Label("University email"),mail,new Label("Password"),pass,sign,reg,msg);
  root.getChildren().add(card);show(root,980,700);
 }
 private void registerDialog(){Dialog<ButtonType>d=new Dialog<>();d.setTitle("Create account");TextField name=new TextField();name.setPromptText("Full name");TextField emailField=new TextField();emailField.setPromptText("Email");PasswordField pw=new PasswordField();pw.setPromptText("Password (8+ characters)");
  VBox v=new VBox(10,name,emailField,pw);v.setPadding(new Insets(15));d.getDialogPane().setContent(v);d.getDialogPane().getButtonTypes().addAll(ButtonType.OK,ButtonType.CANCEL);
  d.showAndWait().ifPresent(b->{if(b==ButtonType.OK)try{accept(Api.post("/auth/register",Map.of("fullName",name.getText(),"email",emailField.getText(),"password",pw.getText())));}catch(Exception ex){alert(ex.getMessage());}});
 }
 private void accept(JsonNode n){Api.token=n.path("token").asText();JsonNode u=n.path("user");role=u.path("role").asText("STUDENT");email=u.path("email").asText();fullName=u.path("fullName").asText();dashboard();}
 private void dashboard(){
  BorderPane root=new BorderPane();root.setStyle("-fx-background-color:"+bg+";");
  VBox side=new VBox(11);side.getStyleClass().add("findit-sidebar");side.setPadding(new Insets(25,15,20,15));side.setPrefWidth(225);
  HBox brand=new HBox(10);brand.setAlignment(Pos.CENTER_LEFT);
  Label mark=new Label("F");mark.setMinSize(36,36);mark.setAlignment(Pos.CENTER);mark.setStyle("-fx-background-color:#8056D5;-fx-background-radius:11;-fx-text-fill:white;-fx-font-size:19px;-fx-font-weight:bold;");
  Label logo=new Label("FindIt");logo.setStyle("-fx-text-fill:white;-fx-font-size:23px;-fx-font-weight:bold;");brand.getChildren().addAll(mark,logo);
  Label campus=new Label("CAMPUS LOST & FOUND");campus.setStyle("-fx-text-fill:#9289AA;-fx-font-size:9px;-fx-font-weight:bold;-fx-letter-spacing:1.2px;");
  HBox userCard=new HBox(10);userCard.setAlignment(Pos.CENTER_LEFT);userCard.setPadding(new Insets(12,9,12,9));userCard.setStyle("-fx-background-color:#24213D;-fx-background-radius:11;");
  Label avatar=new Label(fullName.isBlank()?"U":fullName.substring(0,1).toUpperCase());avatar.setMinSize(34,34);avatar.setAlignment(Pos.CENTER);avatar.setStyle("-fx-background-color:#8060C9;-fx-background-radius:20;-fx-text-fill:white;-fx-font-weight:bold;");
  Label who=new Label(fullName+"\n"+role);who.setStyle("-fx-text-fill:#E8E2F4;-fx-font-size:12px;");userCard.getChildren().addAll(avatar,who);
  side.getChildren().addAll(brand,campus,new Separator(),userCard);
  notificationBadge=new Label();notificationBadge.setStyle("-fx-text-fill:#D7C9F4;-fx-font-size:11px;");
  String[] nav=role.equals("ADMIN")?new String[]{"Overview","All reports","All claims","Users","Activity","Notifications","Profile"}:new String[]{"Overview","Browse reports","My reports","Report an item","My claims","Claims received","Notifications","Preferences","Profile"};
  Label section=new Label(role.equals("ADMIN")?"ADMINISTRATION":"WORKSPACE");section.setStyle("-fx-text-fill:#8F86A8;-fx-font-size:10px;-fx-font-weight:bold;");side.getChildren().add(section);
  List<Button> navButtons=new ArrayList<>();
  for(String item:nav){Button b=navButton(item);if(item.equals("Overview"))b.getStyleClass().add("findit-nav-active");if(item.equals("Notifications"))notificationButton=b;b.setOnAction(e->{for(Button other:navButtons)other.getStyleClass().remove("findit-nav-active");b.getStyleClass().add("findit-nav-active");page(item,root);});navButtons.add(b);side.getChildren().add(b);}
  Region spacer=new Region();VBox.setVgrow(spacer,Priority.ALWAYS);Button logout=navButton("Sign out");logout.setOnAction(e->{if(notificationTimer!=null)notificationTimer.stop();Api.token=null;login();});side.getChildren().addAll(spacer,new Separator(),logout);
// Make the sidebar scrollable
  ScrollPane sideScroll = new ScrollPane(side);
  sideScroll.setFitToWidth(true);
  sideScroll.setHbarPolicy(ScrollPane.ScrollBarPolicy.NEVER);
  sideScroll.setVbarPolicy(ScrollPane.ScrollBarPolicy.AS_NEEDED);
  sideScroll.setPrefWidth(225);
  sideScroll.setMinWidth(190);
  sideScroll.setStyle(
          "-fx-background:#17152D;" +
                  "-fx-background-color:#17152D;"
  );

  root.setLeft(sideScroll);

  page("Overview", root);

// Use a smaller minimum size and maximise to the available screen
  show(root, 1100, 700);
  stage.setMinWidth(800);
  stage.setMinHeight(600);
  stage.setMaximized(true);
 }
 private Button navButton(String t){Button b=new Button(t);b.getStyleClass().add("findit-nav");b.setMaxWidth(Double.MAX_VALUE);b.setAlignment(Pos.CENTER_LEFT);return b;}
 private void page(String title,BorderPane root){
  VBox content=new VBox(18);content.setPadding(new Insets(28,34,34,34));
  Label heading=new Label(title);heading.getStyleClass().add("findit-page-title");
  Label subtitle=new Label(switch(title){case "Overview" -> role.equals("ADMIN")?"Monitor platform activity and manage campus reports.":"Your campus lost and found activity, all in one place.";case "Browse reports" -> "Search reports submitted by your campus community.";case "My reports" -> "Manage the lost and found reports you have submitted.";case "Report an item" -> "Share the details so the right person can find it.";default -> "Manage your FindIt workspace.";});subtitle.getStyleClass().add("findit-muted");
  VBox titleBlock=new VBox(5,heading,subtitle);content.getChildren().add(titleBlock);
  try{
   switch(title){
    case "Overview" -> overview(content);
    case "Browse reports","All reports","My reports" -> reports(content,title.equals("My reports")?"/items?mine=true":title.equals("All reports")?"/admin/items":"/items");
    case "Report an item" -> reportForm(content);
    case "My claims" -> claims(content,"/claims",false);
    case "Claims received" -> claims(content,"/claims/received",true);
    case "All claims" -> claims(content,"/admin/claims",true);
    case "Notifications" -> notifications(content);
    case "Preferences" -> preferences(content);
    case "Profile" -> profile(content);
    case "Users" -> users(content);
    case "Activity" -> activity(content);
    default -> content.getChildren().add(new Label("Select a section from the navigation."));
   }
  }catch(Exception ex){content.getChildren().add(error(ex.getMessage()));}
  ScrollPane scroll=new ScrollPane(content);scroll.setFitToWidth(true);scroll.setHbarPolicy(ScrollPane.ScrollBarPolicy.NEVER);root.setCenter(scroll);
  HBox top=new HBox(12);top.getStyleClass().add("findit-topbar");top.setAlignment(Pos.CENTER_RIGHT);
  Label context=new Label(role.equals("ADMIN")?"Administrator workspace":"Student workspace");context.getStyleClass().add("findit-muted");
  Label initials=new Label(fullName.isBlank()?"U":fullName.substring(0,1).toUpperCase());initials.setMinSize(34,34);initials.setAlignment(Pos.CENTER);initials.setStyle("-fx-background-color:#EEE9F8;-fx-background-radius:20;-fx-text-fill:#493477;-fx-font-weight:bold;");
  Label user=new Label(fullName);user.setStyle("-fx-font-weight:bold;-fx-text-fill:#322653;");top.getChildren().addAll(context,initials,user);root.setTop(top);
 }
 private void overview(VBox box)throws Exception{
  if(role.equals("ADMIN")){JsonNode s=Api.get("/admin/stats");HBox cards=new HBox(12,stat("Users",s.path("users").asText()),stat("Reports",s.path("items").asText()),stat("Claims",s.path("claims").asText()),stat("Open reports",s.path("openItems").asText()));box.getChildren().add(cards);}
  else {HBox cards=new HBox(12,stat("Welcome",fullName),stat("Account","Student"),stat("Updates","30-second refresh"));box.getChildren().add(cards);}
  Label info=new Label(role.equals("ADMIN")?"Administration overview and platform activity.":"Find items, report lost or found property, and follow claims from one place.");info.setStyle("-fx-text-fill:"+muted+";-fx-font-size:14px;");box.getChildren().add(info);
  Button refresh=primary("Refresh overview");refresh.setOnAction(e->{try{page("Overview",(BorderPane)box.getScene().getRoot());}catch(Exception ex){alert(ex.getMessage());}});box.getChildren().add(refresh);
 }
 private VBox stat(String title,String value){VBox b=new VBox(9);b.setPadding(new Insets(20));b.setPrefWidth(205);b.setMinHeight(112);b.getStyleClass().add("findit-card");Label t=new Label(title);t.setStyle("-fx-text-fill:"+muted+";");Label v=new Label(value);v.setStyle("-fx-text-fill:#322653;-fx-font-size:21px;-fx-font-weight:bold;");b.getChildren().addAll(t,v);return b;}
 private void reports(VBox box, String path) throws Exception {
  HBox search = new HBox(8);

  TextField q = new TextField();
  q.setPromptText("Search title, category, location or description");
  q.setPrefWidth(300);

  ComboBox<String> type = new ComboBox<>();
  type.getItems().addAll("ALL", "LOST", "FOUND");
  type.setValue("ALL");

  Button go = primary("Apply filters");
  search.getChildren().addAll(q, type, go);
  box.getChildren().add(search);

  VBox results = new VBox(10);
  box.getChildren().add(results);

  HBox paging = new HBox(10);
  paging.setAlignment(Pos.CENTER_LEFT);

  Button previous = secondary("Previous");
  Button next = secondary("Next");
  Label pageInfo = new Label("Page 1");

  paging.getChildren().addAll(previous, pageInfo, next);
  box.getChildren().add(paging);

  final int[] pageIndex = {0};
  final int pageSize = 20;

  // Use an array to allow the Runnable to reference itself.
  final Runnable[] load = new Runnable[1];

  load[0] = () -> {
   try {
    results.getChildren().clear();

    List<String> params = new ArrayList<>();
    params.add("page=" + pageIndex[0]);
    params.add("size=" + pageSize);

    if (path.contains("mine=true")) {
     params.add("mine=true");
    }

    if (!q.getText().isBlank()) {
     params.add("q=" + java.net.URLEncoder.encode(
             q.getText(),
             java.nio.charset.StandardCharsets.UTF_8
     ));
    }

    if (!type.getValue().equals("ALL")) {
     params.add("type=" + type.getValue());
    }

    String basePath = path.startsWith("/admin")
            ? "/admin/items/page"
            : "/items/page";

    JsonNode response = Api.get(
            basePath + "?" + String.join("&", params)
    );

    JsonNode arr = response.path("content");

    for (JsonNode n : arr) {
     VBox card = new VBox(9);
     card.setPadding(new Insets(17));
     card.getStyleClass().add("findit-card");

     Label name = new Label(n.path("title").asText());
     name.setStyle(
             "-fx-font-size:16px;" +
                     "-fx-font-weight:bold;" +
                     "-fx-text-fill:#29223E;"
     );

     Label detail = new Label(
             n.path("reportType").asText() + " • " +
                     n.path("category").asText() + " • " +
                     n.path("location").asText() + " • " +
                     n.path("status").asText()
     );

     detail.setStyle("-fx-text-fill:" + muted + ";");

     Label desc = new Label(n.path("description").asText());
     desc.setWrapText(true);

     card.getChildren().addAll(name, detail, desc);

     long itemId = n.path("id").asLong();

     Button details = secondary("View details / photo");
     details.setOnAction(e -> showItemDetails(itemId));
     card.getChildren().add(details);

     if (!role.equals("ADMIN")
             && !path.contains("admin")
             && !path.contains("mine=true")
             && n.path("status").asText().equals("OPEN")) {

      Button claim = primary("Submit claim");
      claim.setOnAction(e -> claimDialog(itemId));
      card.getChildren().add(claim);
     }

     if (role.equals("ADMIN") || path.contains("mine=true")) {
      HBox actions = new HBox(8);

      if (path.contains("mine=true")
              && n.path("status").asText().equals("OPEN")) {

       Button edit = secondary("Edit report");
       edit.setOnAction(e -> editReport(n));
       actions.getChildren().add(edit);
      }

      if (n.path("status").asText().equals("OPEN")) {
       Button close = secondary("Close report");

       close.setOnAction(e -> {
        try {
         Api.delete("/items/" + itemId);
         load[0].run();
        } catch (Exception ex) {
         alert(ex.getMessage());
        }
       });

       actions.getChildren().add(close);
      }

      if (!actions.getChildren().isEmpty()) {
       card.getChildren().add(actions);
      }
     }

     results.getChildren().add(card);
    }

    if (arr.isEmpty()) {
     results.getChildren().add(new Label("No reports found."));
    }

    int totalPages = response.path("totalPages").asInt();

    pageInfo.setText(
            "Page " + (pageIndex[0] + 1) +
                    " of " + Math.max(totalPages, 1) +
                    " • " + response.path("totalElements").asLong() +
                    " reports"
    );

    previous.setDisable(!response.path("hasPrevious").asBoolean());
    next.setDisable(!response.path("hasNext").asBoolean());

   } catch (Exception ex) {
    results.getChildren().setAll(error(ex.getMessage()));
    previous.setDisable(true);
    next.setDisable(true);
   }
  };

  go.setOnAction(e -> {
   pageIndex[0] = 0;
   load[0].run();
  });

  previous.setOnAction(e -> {
   if (pageIndex[0] > 0) {
    pageIndex[0]--;
    load[0].run();
   }
  });

  next.setOnAction(e -> {
   pageIndex[0]++;
   load[0].run();
  });

  load[0].run();
 }
 private void reportForm(VBox box){TextField title=new TextField();title.setPromptText("Item title");TextField category=new TextField();category.setPromptText("Category (e.g. Electronics)");ComboBox<String> type=new ComboBox<>();type.getItems().addAll("LOST","FOUND");type.setValue("LOST");TextField location=new TextField();location.setPromptText("Location");DatePicker eventDate=new DatePicker();eventDate.setPromptText("Date item was lost/found (optional)");TextArea description=new TextArea();description.setPromptText("Description and identifying details");description.setPrefRowCount(4);
  Label photoName=new Label("No photo selected");final Path[] selected={null};ImageView preview=new ImageView();preview.setPreserveRatio(true);preview.setFitWidth(260);preview.setFitHeight(180);preview.setVisible(false);preview.setManaged(false);Button choose=secondary("Choose photo (PNG/JPEG/WEBP, max 5 MB)");
  choose.setOnAction(e->{FileChooser fc=new FileChooser();fc.setTitle("Choose item photo");fc.getExtensionFilters().add(new FileChooser.ExtensionFilter("Images","*.png","*.jpg","*.jpeg","*.webp"));java.io.File f=fc.showOpenDialog(stage);if(f!=null){try{Image image=new Image(f.toURI().toString(),260,180,true,true);if(image.isError())throw new IllegalArgumentException("The selected file is not a readable image.");selected[0]=f.toPath();photoName.setText(f.getName());preview.setImage(image);preview.setVisible(true);preview.setManaged(true);}catch(Exception ex){alert(ex.getMessage());}}});
  Button save=primary("Publish report");Label msg=new Label();box.getChildren().addAll(title,category,type,location,new Label("Date lost/found"),eventDate,description,choose,photoName,preview,save,msg);
  save.setOnAction(e->{if(title.getText().isBlank()||category.getText().isBlank()||location.getText().isBlank()){msg.setText("Title, category and location are required.");return;}Map<String,Object> payload=Map.of("title",title.getText(),"category",category.getText(),"reportType",type.getValue(),"location",location.getText(),"description",description.getText(),"eventDate",eventDate.getValue()==null?"":eventDate.getValue().toString());Path photo=selected[0];runAsync(save,()->{JsonNode n=Api.post("/items",payload);long id=n.path("id").asLong();if(photo!=null){try{Api.upload("/items/"+id+"/photo",photo);}catch(Exception photoError){return "Report #"+id+" was created, but its photo upload failed: "+photoError.getMessage()+". You can retry from My Reports.";}}return "Report created successfully. Reference #"+id;},msg::setText,msg);});}
 private void editReport(JsonNode item){Dialog<ButtonType>d=new Dialog<>();d.setTitle("Edit report");TextField title=new TextField(item.path("title").asText());TextField category=new TextField(item.path("category").asText());ComboBox<String> type=new ComboBox<>();type.getItems().addAll("LOST","FOUND");type.setValue(item.path("reportType").asText());TextField location=new TextField(item.path("location").asText());DatePicker eventDate=new DatePicker();String existingDate=item.path("eventDate").asText("");if(!existingDate.isBlank())try{eventDate.setValue(java.time.Instant.parse(existingDate).atZone(java.time.ZoneOffset.UTC).toLocalDate());}catch(Exception ignored){}TextArea description=new TextArea(item.path("description").asText());VBox v=new VBox(8,new Label("Title"),title,new Label("Category"),category,new Label("Type"),type,new Label("Location"),location,new Label("Date lost/found"),eventDate,new Label("Description"),description);v.setPadding(new Insets(12));d.getDialogPane().setContent(v);d.getDialogPane().getButtonTypes().addAll(ButtonType.OK,ButtonType.CANCEL);d.showAndWait().ifPresent(b->{if(b==ButtonType.OK)try{Api.put("/items/"+item.path("id").asLong(),Map.of("title",title.getText(),"category",category.getText(),"reportType",type.getValue(),"location",location.getText(),"description",description.getText(),"eventDate",eventDate.getValue()==null?"":eventDate.getValue().toString()));alert("Report updated.");}catch(Exception ex){alert(ex.getMessage());}});}
 private void showItemDetails(long id){try{JsonNode n=Api.get("/items/"+id);Dialog<Void>d=new Dialog<>();d.setTitle("Report details");VBox v=new VBox(8,new Label(n.path("title").asText()),new Label(n.path("reportType").asText()+" • "+n.path("category").asText()),new Label("Location: "+n.path("location").asText()),new Label("Date lost/found: "+(n.path("eventDate").asText().isBlank()?"Not provided":n.path("eventDate").asText())),new Label(n.path("description").asText()));if(n.path("hasPhoto").asBoolean()){byte[] bytes=Api.photo(id);if(bytes!=null){ImageView iv=new ImageView(new Image(new java.io.ByteArrayInputStream(bytes)));iv.setPreserveRatio(true);iv.setFitWidth(420);iv.setFitHeight(280);v.getChildren().add(iv);}}v.setPadding(new Insets(15));d.getDialogPane().setContent(v);d.getDialogPane().getButtonTypes().add(ButtonType.CLOSE);d.showAndWait();}catch(Exception ex){alert(ex.getMessage());}}
 private void startNotificationPolling(){if(notificationTimer!=null)notificationTimer.stop();Runnable refresh=()->{Thread worker=new Thread(()->{try{JsonNode result=Api.get("/notifications/unread-count");long count=result.path("count").asLong();Platform.runLater(()->{if(notificationButton!=null)notificationButton.setText(count==0?"Notifications":"Notifications ("+count+")");});}catch(Exception ignored){}} ,"findit-notification-poll");worker.setDaemon(true);worker.start();};refresh.run();notificationTimer=new Timeline(new KeyFrame(Duration.seconds(30),e->refresh.run()));notificationTimer.setCycleCount(Animation.INDEFINITE);notificationTimer.play();}
 private void claimDialog(long id){TextInputDialog d=new TextInputDialog();d.setTitle("Submit claim");d.setHeaderText("Explain why this item belongs to you");d.setContentText("Claim message:");d.showAndWait().ifPresent(m->{try{Api.post("/items/"+id+"/claims",Map.of("message",m));alert("Claim submitted.");}catch(Exception ex){alert(ex.getMessage());}});}
 private void claims(VBox box,String path,boolean decisions)throws Exception{JsonNode arr=Api.get(path);for(JsonNode n:arr){VBox c=new VBox(8);c.setPadding(new Insets(16));c.getStyleClass().add("findit-card");c.getChildren().addAll(new Label(n.path("itemTitle").asText()+" — "+n.path("status").asText()),new Label(n.path("claimant").asText()),new Label(n.path("message").asText()));if(decisions&&n.path("status").asText().equals("PENDING")){HBox actions=new HBox(8);Button yes=primary("Approve");Button no=secondary("Reject");yes.setOnAction(e->decide(n.path("id").asLong(),"APPROVED",box));no.setOnAction(e->decide(n.path("id").asLong(),"REJECTED",box));actions.getChildren().addAll(yes,no);c.getChildren().add(actions);}box.getChildren().add(c);}if(arr.isEmpty())box.getChildren().add(new Label("No claims to display."));}
 private void decide(long id,String status,VBox box){try{Api.put("/claims/"+id+"/decision",Map.of("status",status));page(role.equals("ADMIN")?"All claims":"Claims received",(BorderPane)box.getScene().getRoot());}catch(Exception ex){alert(ex.getMessage());}}
 private void notifications(VBox box)throws Exception{JsonNode arr=Api.get("/notifications");for(JsonNode n:arr){HBox row=new HBox(12);Label msg=new Label(n.path("message").asText()+(n.path("read").asBoolean()?"":"  • NEW"));msg.setWrapText(true);Button read=secondary("Mark read");read.setOnAction(e->{try{Api.put("/notifications/"+n.path("id").asLong()+"/read",Map.of());page("Notifications",(BorderPane)box.getScene().getRoot());}catch(Exception ex){alert(ex.getMessage());}});row.getChildren().addAll(msg,read);box.getChildren().add(row);}if(arr.isEmpty())box.getChildren().add(new Label("No notifications yet."));}
 private void preferences(VBox box)throws Exception{JsonNode p=Api.get("/preferences");CheckBox inApp=new CheckBox("In-app notifications");inApp.setSelected(p.path("inAppEnabled").asBoolean());CheckBox emailBox=new CheckBox("Email notifications (requires SMTP configuration)");emailBox.setSelected(p.path("emailEnabled").asBoolean());Button save=primary("Save preferences");save.setOnAction(e->{try{Api.put("/preferences",Map.of("inAppEnabled",inApp.isSelected(),"emailEnabled",emailBox.isSelected()));alert("Preferences saved.");}catch(Exception ex){alert(ex.getMessage());}});box.getChildren().addAll(inApp,emailBox,save);}
 private void profile(VBox box)throws Exception{JsonNode me=Api.get("/me");TextField name=new TextField(me.path("fullName").asText());TextField mail=new TextField(me.path("email").asText());mail.setEditable(false);Button save=primary("Update profile");save.setOnAction(e->{try{if(name.getText().isBlank())throw new IllegalArgumentException("Name is required");Api.put("/me",Map.of("fullName",name.getText()));alert("Profile updated.");}catch(Exception ex){alert(ex.getMessage());}});Button change=secondary("Change password");change.setOnAction(e->changePasswordDialog());box.getChildren().addAll(new Label("Full name"),name,new Label("Email"),mail,save,new Separator(),change);}
 private void changePasswordDialog(){Dialog<ButtonType>d=new Dialog<>();d.setTitle("Change password");PasswordField current=new PasswordField();current.setPromptText("Current password");PasswordField next=new PasswordField();next.setPromptText("New password (at least 8 characters)");PasswordField confirm=new PasswordField();confirm.setPromptText("Confirm new password");VBox v=new VBox(8,current,next,confirm);v.setPadding(new Insets(12));d.getDialogPane().setContent(v);d.getDialogPane().getButtonTypes().addAll(ButtonType.OK,ButtonType.CANCEL);d.showAndWait().ifPresent(b->{if(b==ButtonType.OK)try{if(!next.getText().equals(confirm.getText()))throw new IllegalArgumentException("New passwords do not match");Api.put("/me/password",Map.of("currentPassword",current.getText(),"newPassword",next.getText()));alert("Password changed successfully.");}catch(Exception ex){alert(ex.getMessage());}});}
 private void users(VBox box)throws Exception{JsonNode arr=Api.get("/admin/users");for(JsonNode u:arr){HBox row=new HBox(12);row.setAlignment(Pos.CENTER_LEFT);Label info=new Label(u.path("fullName").asText()+" — "+u.path("email").asText()+" — "+u.path("role").asText());ComboBox<String> roleBox=new ComboBox<>();roleBox.getItems().addAll("STUDENT","ADMIN");roleBox.setValue(u.path("role").asText());Button update=secondary("Update role");update.setOnAction(e->{try{Api.put("/admin/users/"+u.path("id").asLong()+"/role",Map.of("role",roleBox.getValue()));alert("Role updated.");}catch(Exception ex){alert(ex.getMessage());}});CheckBox active=new CheckBox("Active");active.setSelected(u.path("active").asBoolean(true));Button status=secondary("Save account status");status.setOnAction(e->{try{Api.put("/admin/users/"+u.path("id").asLong()+"/active",Map.of("active",active.isSelected()));alert("Account status updated.");}catch(Exception ex){alert(ex.getMessage());}});row.getChildren().addAll(info,roleBox,update,active,status);box.getChildren().add(row);}}
 private void activity(VBox box)throws Exception{JsonNode arr=Api.get("/admin/activity");for(JsonNode n:arr){VBox row=new VBox(5);row.setPadding(new Insets(14));row.getStyleClass().add("findit-card");Label action=new Label(n.path("action").asText()+" — "+n.path("targetType").asText()+" #"+n.path("targetId").asText());action.setStyle("-fx-font-weight:bold;");Label detail=new Label(n.path("actorEmail").asText()+" • "+n.path("details").asText()+" • "+n.path("createdAt").asText());detail.setWrapText(true);row.getChildren().addAll(action,detail);box.getChildren().add(row);}if(arr.isEmpty())box.getChildren().add(new Label("No activity recorded yet."));}
 private <T> void runAsync(Button button,Callable<T> work,Consumer<T> success,Label status){button.setDisable(true);status.setText("Please wait…");CompletableFuture.supplyAsync(()->{try{return work.call();}catch(Exception ex){throw new CompletionException(ex);}}).whenComplete((value,failure)->Platform.runLater(()->{button.setDisable(false);if(failure!=null){Throwable cause=failure instanceof CompletionException&&failure.getCause()!=null?failure.getCause():failure;status.setText(Objects.toString(cause.getMessage(),"Request failed"));}else success.accept(value);}));}
 private Button primary(String t){Button b=new Button(t);b.getStyleClass().add("findit-primary");return b;}
 private Button secondary(String t){Button b=new Button(t);b.getStyleClass().add("findit-secondary");return b;}
 private Label error(String t){Label l=new Label(t);l.setStyle("-fx-text-fill:#B42345;");l.setWrapText(true);return l;}
 private void alert(String t){Alert a=new Alert(Alert.AlertType.INFORMATION,t,ButtonType.OK);a.showAndWait();}
 private void show(Parent p,int w,int h){Scene scene=new Scene(p,w,h);java.net.URL css=getClass().getResource("/com/findit/client/findit.css");if(css!=null)scene.getStylesheets().add(css.toExternalForm());stage.setScene(scene);stage.setWidth(w);stage.setHeight(h);stage.centerOnScreen();stage.show();}
 public static void main(String[]args){launch(args);}
}
